#include <QGuiApplication>
#include <QQmlApplicationEngine>
#include <QQmlContext>
#include <QNetworkAccessManager>
#include <QNetworkRequest>
#include <QNetworkReply>
#include <QUrl>
#include <QJsonDocument>
#include <QJsonObject>
#include <QSettings>
#include <QTimer>
#include <QRegularExpression>
#include <QObject>

class ApiClient final : public QObject
{
    Q_OBJECT
    Q_PROPERTY(QString apiBase READ apiBase WRITE setApiBase NOTIFY apiBaseChanged)
    Q_PROPERTY(QString status READ status NOTIFY statusChanged)
    Q_PROPERTY(bool checking READ checking NOTIFY checkingChanged)

public:
    explicit ApiClient(QObject *parent = nullptr)
        : QObject(parent), m_network(this)
    {
        QSettings settings;
        m_apiBase = settings.value(QStringLiteral("apiBase")).toString();
        m_status = QStringLiteral("Enter your private API address to test the connection.");
    }

    QString apiBase() const { return m_apiBase; }
    QString status() const { return m_status; }
    bool checking() const { return m_checking; }

    void setApiBase(const QString &value)
    {
        const QString cleaned = value.trimmed().remove(QRegularExpression("/+$"));
        if (cleaned == m_apiBase)
            return;
        m_apiBase = cleaned;
        QSettings settings;
        settings.setValue(QStringLiteral("apiBase"), m_apiBase);
        emit apiBaseChanged();
    }

    Q_INVOKABLE void checkConnection()
    {
        const QUrl base(m_apiBase);
        if (!base.isValid() || (base.scheme() != QStringLiteral("https")
            && base.host() != QStringLiteral("127.0.0.1")
            && base.host() != QStringLiteral("localhost"))) {
            setStatus(QStringLiteral("Use your HTTPS API address."));
            return;
        }
        if (base.host().isEmpty()) {
            setStatus(QStringLiteral("Enter a valid API address."));
            return;
        }

        if (m_activeReply) {
            m_activeReply->abort();
            m_activeReply->deleteLater();
            m_activeReply = nullptr;
        }

        QUrl healthUrl = base;
        QString path = healthUrl.path();
        if (path.endsWith('/'))
            path.chop(1);
        healthUrl.setPath(path + QStringLiteral("/api/health"));

        QNetworkRequest request(healthUrl);
        request.setHeader(QNetworkRequest::UserAgentHeader, QStringLiteral("Kryzowatch-Android-Test/0.1"));
        request.setRawHeader("Accept", "application/json");
        request.setAttribute(QNetworkRequest::RedirectPolicyAttribute, QNetworkRequest::ManualRedirectPolicy);

        setChecking(true);
        setStatus(QStringLiteral("Checking private API…"));
        QNetworkReply *reply = m_network.get(request);
        m_activeReply = reply;
        QTimer::singleShot(12000, reply, [reply]() {
            if (reply->isRunning())
                reply->abort();
        });

        connect(reply, &QNetworkReply::finished, this, [this, reply]() {
            if (m_activeReply == reply)
                m_activeReply = nullptr;
            const QByteArray body = reply->readAll();
            const auto error = reply->error();
            const int httpStatus = reply->attribute(QNetworkRequest::HttpStatusCodeAttribute).toInt();
            reply->deleteLater();
            setChecking(false);

            if (error != QNetworkReply::NoError) {
                setStatus(QStringLiteral("Connection failed: ") + replyErrorText(error));
                return;
            }

            const QJsonDocument doc = QJsonDocument::fromJson(body);
            if (httpStatus != 200 || !doc.isObject()
                || !doc.object().value(QStringLiteral("ok")).toBool()) {
                setStatus(QStringLiteral("API responded, but health check was not successful (HTTP %1).").arg(httpStatus));
                return;
            }
            setStatus(QStringLiteral("Connected — Kryzowatch API is responding."));
        });
    }

signals:
    void apiBaseChanged();
    void statusChanged();
    void checkingChanged();

private:
    void setStatus(const QString &value)
    {
        if (m_status == value)
            return;
        m_status = value;
        emit statusChanged();
    }

    void setChecking(bool value)
    {
        if (m_checking == value)
            return;
        m_checking = value;
        emit checkingChanged();
    }

    static QString replyErrorText(QNetworkReply::NetworkError error)
    {
        Q_UNUSED(error);
        return QStringLiteral("check the address and network, then retry.");
    }

    QNetworkAccessManager m_network;
    QNetworkReply *m_activeReply = nullptr;
    QString m_apiBase;
    QString m_status;
    bool m_checking = false;
};

int main(int argc, char *argv[])
{
    QCoreApplication::setOrganizationName(QStringLiteral("Kryzowatch"));
    QCoreApplication::setApplicationName(QStringLiteral("Kryzowatch"));
    QGuiApplication app(argc, argv);

    ApiClient api;
    QQmlApplicationEngine engine;
    engine.rootContext()->setContextProperty(QStringLiteral("apiClient"), &api);
    engine.loadFromModule(QStringLiteral("Kryzowatch"), QStringLiteral("Main"));
    if (engine.rootObjects().isEmpty())
        return 1;

    return app.exec();
}

#include "main.moc"
