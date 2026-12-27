# Keep native entry points and SDL/JNI bridge classes when the runtime is integrated.
-keepclasseswithmembernames class * {
    native <methods>;
}
