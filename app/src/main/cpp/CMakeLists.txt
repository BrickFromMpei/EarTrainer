cmake_minimum_required(VERSION 3.22.1)
project(fluidwrapper C CXX)
enable_language(CXX)

# Заголовки FluidSynth (из релиза) и готовые .so в jniLibs.
set(FLUID_INCLUDE_DIR ${CMAKE_CURRENT_SOURCE_DIR}/include_fluidsynth)
set(FLUID_JNILIBS_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../jniLibs/${ANDROID_ABI})

add_library(fluidsynth SHARED IMPORTED)
set_target_properties(
    fluidsynth
    PROPERTIES IMPORTED_LOCATION ${FLUID_JNILIBS_DIR}/libfluidsynth.so
)

find_library(log-lib log)

add_library(fluidwrapper SHARED fluid_wrapper.cpp)

target_include_directories(fluidwrapper PRIVATE ${FLUID_INCLUDE_DIR})

target_link_libraries(
    fluidwrapper
    fluidsynth
    ${log-lib}
    android
)
