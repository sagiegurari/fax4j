cmake_minimum_required(VERSION 3.16)
project(fax4j_exe LANGUAGES CXX)

if(NOT CMAKE_GENERATOR STREQUAL "Visual Studio 17 2022" OR NOT MSVC
   OR NOT CMAKE_VS_PLATFORM_NAME STREQUAL "Win32")
    message(FATAL_ERROR "Use Visual Studio 2022 with -A Win32")
endif()
set(CMAKE_CONFIGURATION_TYPES Release CACHE STRING "" FORCE)
string(REGEX REPLACE "(^| )/W[0-4]( |$)" " " CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS}")

set(JAVA_HOME "$ENV{JAVA_HOME}" CACHE PATH "JDK root")
if(NOT EXISTS "${JAVA_HOME}/include/jni.h" OR NOT EXISTS "${JAVA_HOME}/include/win32/jni_md.h")
    message(FATAL_ERROR "JAVA_HOME must point to a Windows JDK")
endif()
set(FAX4J_DLL_DIR "" CACHE PATH "Directory containing the Win32 Release fax4j.lib and fax4j.dll")
if(NOT EXISTS "${FAX4J_DLL_DIR}/fax4j.lib" OR NOT EXISTS "${FAX4J_DLL_DIR}/fax4j.dll")
    message(FATAL_ERROR "FAX4J_DLL_DIR must contain the Win32 Release DLL and import library")
endif()

add_executable(fax4j_exe fax4jwrapper.cpp)
target_include_directories(fax4j_exe PRIVATE
    "${CMAKE_CURRENT_SOURCE_DIR}/../dll" "${JAVA_HOME}/include" "${JAVA_HOME}/include/win32")
target_compile_definitions(fax4j_exe PRIVATE WIN32 NDEBUG)
target_compile_options(fax4j_exe PRIVATE /W4 /WX /permissive- /EHsc)
target_link_libraries(fax4j_exe PRIVATE "${FAX4J_DLL_DIR}/fax4j.lib")
set_target_properties(fax4j_exe PROPERTIES OUTPUT_NAME fax4j MSVC_RUNTIME_LIBRARY MultiThreaded)
add_custom_command(TARGET fax4j_exe POST_BUILD
    COMMAND "${CMAKE_COMMAND}" -E copy_if_different
        "${FAX4J_DLL_DIR}/fax4j.dll" "$<TARGET_FILE_DIR:fax4j_exe>/fax4j.dll")
