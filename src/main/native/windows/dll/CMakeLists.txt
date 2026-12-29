cmake_minimum_required(VERSION 3.16)
project(fax4j_dll LANGUAGES CXX)

if(NOT CMAKE_GENERATOR STREQUAL "Visual Studio 17 2022" OR NOT MSVC
   OR NOT CMAKE_VS_PLATFORM_NAME MATCHES "^(Win32|x64)$")
    message(FATAL_ERROR "Use Visual Studio 2022 with -A Win32 or -A x64")
endif()
set(CMAKE_CONFIGURATION_TYPES Release CACHE STRING "" FORCE)
string(REGEX REPLACE "(^| )/W[0-4]( |$)" " " CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS}")

set(JAVA_HOME "$ENV{JAVA_HOME}" CACHE PATH "JDK root")
if(NOT EXISTS "${JAVA_HOME}/include/jni.h" OR NOT EXISTS "${JAVA_HOME}/include/win32/jni_md.h")
    message(FATAL_ERROR "JAVA_HOME must point to a Windows JDK")
endif()

add_library(fax4j_dll SHARED
    fax4j.cpp
    org_fax4j_spi_windows_WindowsJNIFaxClientSpi.cpp
    org_fax4j_spi_windows_WindowsJNIFaxClientSpi.h
    fax4j.h)
target_include_directories(fax4j_dll PRIVATE "${JAVA_HOME}/include" "${JAVA_HOME}/include/win32")
target_compile_definitions(fax4j_dll PRIVATE WIN32 NDEBUG _WINDOWS _USRDLL FAX4J_EXPORTS)
target_compile_options(fax4j_dll PRIVATE /W4 /WX /permissive- /EHsc)
target_link_libraries(fax4j_dll PRIVATE winfax)
set_target_properties(fax4j_dll PROPERTIES
    OUTPUT_NAME fax4j
    MSVC_RUNTIME_LIBRARY MultiThreaded)
