import QtQuick 2.12
import QtQuick.Controls 2.5
import QtQuick.Layouts 1.12

ApplicationWindow {
    id: window
    visible: true
    width: 1100
    height: 720
    minimumWidth: 360
    minimumHeight: 560
    title: "Kryzowatch"

    color: "#090b12"

    ColumnLayout {
        anchors.fill: parent
        anchors.margins: 28
        spacing: 18

        RowLayout {
            Layout.fillWidth: true
            Label {
                text: "KRYZO"
                color: "#f5f6fb"
                font.pixelSize: 24
                font.bold: true
            }
            Label {
                text: "WATCH"
                color: "#b5f36b"
                font.pixelSize: 24
                font.bold: true
            }
            Item { Layout.fillWidth: true }
            Label {
                text: "NATIVE APP • PREVIEW"
                color: "#9299ad"
                font.pixelSize: 11
            }
        }

        Rectangle {
            Layout.fillWidth: true
            Layout.fillHeight: true
            radius: 22
            color: "#111522"
            border.color: "#252a3a"

            ColumnLayout {
                anchors.centerIn: parent
                width: Math.min(parent.width - 48, 620)
                spacing: 16

                Label {
                    Layout.fillWidth: true
                    text: "Your next watch starts here."
                    color: "#f5f6fb"
                    font.pixelSize: 32
                    font.bold: true
                    horizontalAlignment: Text.AlignHCenter
                    wrapMode: Text.WordWrap
                }
                Label {
                    Layout.fillWidth: true
                    text: "Kryzowatch is an app-only platform. Sign-in, catalogue and playback screens will connect to the private API in the next development stages."
                    color: "#9299ad"
                    horizontalAlignment: Text.AlignHCenter
                    wrapMode: Text.WordWrap
                }
                Label {
                    Layout.fillWidth: true
                    text: "Native client foundation"
                    color: "#b5f36b"
                    font.pixelSize: 13
                    horizontalAlignment: Text.AlignHCenter
                }
            }
        }
    }
}
