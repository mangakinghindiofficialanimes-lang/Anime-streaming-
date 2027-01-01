cmake_minimum_required(VERSION 3.16)
project(KryzowatchClient VERSION 0.1.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_AUTOMOC ON)
set(CMAKE_AUTORCC ON)

find_package(Qt5 5.15.2 REQUIRED COMPONENTS Core Gui Qml Quick)

add_executable(KryzowatchClient
    src/main.cpp
    qml.qrc
)

target_link_libraries(KryzowatchClient PRIVATE
    Qt5::Core
    Qt5::Gui
    Qt5::Qml
    Qt5::Quick
)
