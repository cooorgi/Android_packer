cmake_minimum_required(VERSION 3.22.1)
project(core_payload)

add_library(
    core_payload
    SHARED
    src/main/cpp/native_dex_provider.c
)

target_link_libraries(core_payload log)
