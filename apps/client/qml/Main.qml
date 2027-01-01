import QtQuick 2.12
import QtQuick.Controls 2.5
import QtQuick.Layouts 1.12

ApplicationWindow {
    id: window
    visible: true
    width: 440
    height: 780
    minimumWidth: 360
    minimumHeight: 560
    title: "Kryzowatch — Android Test"
    color: "#090b12"

    ScrollView {
        anchors.fill: parent
        clip: true

        ColumnLayout {
            width: window.width - 40
            anchors.horizontalCenter: parent.horizontalCenter
            spacing: 18

            Item { Layout.preferredHeight: 12 }

            RowLayout {
                Layout.fillWidth: true
                Label { text: "KRYZO"; color: "#f5f6fb"; font.pixelSize: 25; font.bold: true }
                Label { text: "WATCH"; color: "#b5f36b"; font.pixelSize: 25; font.bold: true }
                Item { Layout.fillWidth: true }
                Label { text: "PRIVATE TEST"; color: "#9299ad"; font.pixelSize: 10; font.bold: true }
            }

            Rectangle {
                Layout.fillWidth: true
                Layout.preferredHeight: 230
                radius: 22
                color: "#111522"
                border.color: "#252a3a"
                ColumnLayout {
                    anchors.centerIn: parent
                    width: parent.width - 36
                    spacing: 12
                    Label {
                        Layout.fillWidth: true
                        text: "Your next watch starts here."
                        color: "#f5f6fb"
                        font.pixelSize: 30
                        font.bold: true
                        wrapMode: Text.WordWrap
                        horizontalAlignment: Text.AlignHCenter
                    }
                    Label {
                        Layout.fillWidth: true
                        text: "Kryzowatch Android test build"
                        color: "#b5f36b"
                        font.pixelSize: 14
                        horizontalAlignment: Text.AlignHCenter
                    }
                    Label {
                        Layout.fillWidth: true
                        text: "This is a private development build, not a public release."
                        color: "#9299ad"
                        font.pixelSize: 12
                        wrapMode: Text.WordWrap
                        horizontalAlignment: Text.AlignHCenter
                    }
                }
            }

            Label {
                text: "BACKEND CONNECTION"
                color: "#b5f36b"
                font.pixelSize: 11
                font.bold: true
            }

            Label {
                Layout.fillWidth: true
                text: "Enter the HTTPS address of your deployed Kryzowatch API. It is saved locally on this test device."
                color: "#9299ad"
                wrapMode: Text.WordWrap
                font.pixelSize: 13
            }

            TextField {
                id: apiAddress
                Layout.fillWidth: true
                text: apiClient.apiBase
                placeholderText: "https://your-kryzowatch-api.workers.dev"
                color: "#f5f6fb"
                placeholderTextColor: "#72798d"
                selectByMouse: true
                onEditingFinished: apiClient.apiBase = text
                background: Rectangle {
                    radius: 12
                    color: "#111522"
                    border.color: "#30384a"
                }
            }

            Button {
                Layout.fillWidth: true
                Layout.preferredHeight: 48
                text: apiClient.checking ? "Checking…" : "Test API connection"
                enabled: !apiClient.checking
                onClicked: {
                    apiClient.apiBase = apiAddress.text
                    apiClient.checkConnection()
                }
                contentItem: Text {
                    text: parent.text
                    color: "#11170b"
                    font.bold: true
                    horizontalAlignment: Text.AlignHCenter
                    verticalAlignment: Text.AlignVCenter
                }
                background: Rectangle { radius: 24; color: parent.enabled ? "#b5f36b" : "#718653" }
            }

            Rectangle {
                Layout.fillWidth: true
                radius: 12
                color: "#111522"
                border.color: "#252a3a"
                implicitHeight: statusText.implicitHeight + 28
                Label {
                    id: statusText
                    anchors.fill: parent
                    anchors.margins: 14
                    text: apiClient.status
                    color: "#d8deea"
                    wrapMode: Text.WordWrap
                    font.pixelSize: 13
                    verticalAlignment: Text.AlignVCenter
                }
            }

            Label {
                Layout.fillWidth: true
                text: "TEST BUILD • NO PUBLIC DISTRIBUTION"
                color: "#72798d"
                font.pixelSize: 10
                horizontalAlignment: Text.AlignHCenter
            }
            Item { Layout.preferredHeight: 18 }
        }
    }
}
