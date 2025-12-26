# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# 데이터 모델 보호 (API 요청/응답)
# ============================================
-keep class studio.daily.moonjero.core.** { *; }

# ============================================
# 카카오 SDK
# ============================================
-keep class com.kakao.sdk.**.model.* { <fields>; }

# https://github.com/square/okhttp/pull/6792
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.*
-dontwarn org.openjsse.**

# refrofit2 (with r8 full mode)
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowoptimization,allowshrinking,allowobfuscation class <3>
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# 카카오 인증
-keep class com.kakao.sdk.auth.** { *; }
-keep class com.kakao.sdk.user.** { *; }
-keep class com.kakao.sdk.common.** { *; }



# Gson이 사용하는 카카오 SDK 클래스
-keep class com.kakao.sdk.**.model.** { *; }
-keepclassmembers class com.kakao.sdk.**.model.** { *; }

# 리플렉션 사용 방지
-dontwarn com.kakao.sdk.**

# ============================================
# Gson
# ============================================
-keep class com.google.gson.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# Gson이 사용하는 필드 이름 유지
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ============================================
# Retrofit
# ============================================
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeInvisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeInvisibleParameterAnnotations

-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# ============================================
# OkHttp
# ============================================
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# ============================================
# Firebase (사용 중이라면)
# ============================================
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# UpdateManager 유지
-keep class studio.daily.moonjero.core.update.UpdateManager { *; }
-keep class studio.daily.moonjero.core.update.** { *; }

# Google Play Core (In-App Update)
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# Hilt가 UpdateManager를 주입할 수 있도록
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}

# ============================================
# Kotlin Coroutines
# ============================================
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.** {
    volatile <fields>;
}

# ============================================
# Kotlinx Serialization (사용 중일 경우만)
# ============================================
-keepattributes InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}

-keep,includedescriptorclasses class studio.daily.moonjero.data.core.**$$serializer { *; }
-keepclassmembers class studio.daily.moonjero.data.core.** {
    *** Companion;
}
-keepclasseswithmembers class studio.daily.moonjero.data.core.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# ============================================
# 디버깅 (크래시 로그에서 라인 번호 확인용)
# ============================================
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

