# QR Scanner - Verificador de Entradas para Graduación

Aplicación Android diseñada para verificar la autenticidad de entradas en eventos de graduación mediante el escaneo de códigos QR. La aplicación escanea el código QR de la entrada y verifica su validez contra una base de datos para controlar el acceso al evento.

## Descripción del Proyecto

Esta aplicación es el componente móvil de un sistema de control de acceso para graduaciones. Funciona escaneando códigos QR impresos en las entradas de los invitados y verificando su autenticidad en tiempo real. El sistema está diseñado para ser ligero, compatible con una amplia gama de dispositivos Android, y fácil de usar por el personal de seguridad en el evento.

**Flujo de trabajo:**
1. El personal de seguridad escanea el código QR de la entrada
2. La aplicación lee el contenido del QR (identificador único de la entrada)
3. El sistema verifica el identificador contra la base de datos de entradas válidas
4. Se muestra el resultado (entrada válida/inválida) en la pantalla

## Stack de Tecnologías

- **Kotlin**: Lenguaje de programación moderno para Android
- **Gradle**: Sistema de compilación y gestión de dependencias
- **ZXing (Zebra Crossing)**: Biblioteca ligera de escaneo de códigos de barras/QR
- **CameraX**: Biblioteca de cámara de Android Jetpack (simplifica el acceso a la cámara)
- **AndroidX**: Bibliotecas modernas de Android (Core, AppCompat, Material Design)
- **MinSdk 21**: Compatible con Android 5.0+ para máxima compatibilidad de dispositivos

## Características

- Escaneo de códigos QR en tiempo real
- Interfaz simple optimizada para uso rápido en eventos
- Alta compatibilidad con dispositivos Android antiguos y modernos
- APK optimizado (~2.7MB por arquitectura)
- Solicita permiso de cámara en tiempo de ejecución
- Diseño responsivo con Material Design

## Requisitos Previos

Antes de compilar el proyecto, asegúrate de tener configuradas las siguientes variables de entorno:

- **JAVA_HOME**: Debe apuntar a tu instalación de JDK (se recomienda JDK 8 o superior)
- **ANDROID_HOME**: Debe apuntar a tu instalación de Android SDK
- **PATH**: Debe incluir las herramientas de Android SDK y Gradle

Ejemplo de configuración (Linux/macOS):
```bash
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/tools:$ANDROID_HOME/build-tools/34.0.0
```

## Compilación

### 1. Compilar el APK debug

Ejecuta el siguiente comando en la raíz del proyecto:

```bash
./gradlew assembleDebug
```

Este comando:
- Descarga las dependencias necesarias
- Compila el código Kotlin
- Genera el APK en `app/build/outputs/apk/debug/app-debug.apk`

### 2. Instalar el APK en un dispositivo conectado

Opción A: Usando adb directamente
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Opción B: Usando Gradle
```bash
./gradlew installDebug
```

### 3. Compilar el APK release (optimizado)

Para compilar la versión release con minificación y optimización:

```bash
./gradlew assembleRelease
```

Los APKs se generarán en `app/build/outputs/apk/release/` divididos por arquitectura:
- `app-armeabi-v7a-release-unsigned.apk` (~2.7MB) - Para dispositivos ARM 32-bit
- `app-arm64-v8a-release-unsigned.apk` (~2.7MB) - Para dispositivos ARM 64-bit
- `app-x86-release-unsigned.apk` (~2.7MB) - Para dispositivos x86
- `app-x86_64-release-unsigned.apk` (~2.7MB) - Para dispositivos x86_64

### 4. Comandos útiles

```bash
# Compilar APK debug
./gradlew assembleDebug

# Compilar APK release
./gradlew assembleRelease

# Limpiar archivos de compilación
./gradlew clean

# Instalar APK debug en dispositivo conectado
./gradlew installDebug

# Instalar APK específico con adb
adb install app/build/outputs/apk/debug/app-debug.apk

# Ver dispositivos conectados
adb devices

# Ver arquitectura del dispositivo
adb shell getprop ro.product.cpu.abi

# Ver logs de la aplicación
adb logcat | grep "com.miapp"
```

## Estructura del Proyecto

```
QRScanner/
├── app/
│   ├── build.gradle.kts          # Configuración de Gradle a nivel de app
│   ├── proguard-rules.pro        # Reglas de ProGuard
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── kotlin/com/miapp/
│           │   └── MainActivity.kt
│           └── res/
│               ├── layout/
│               │   └── activity_main.xml
│               ├── values/
│               │   ├── colors.xml
│               │   ├── strings.xml
│               │   └── themes.xml
│               └── xml/
│                   ├── backup_rules.xml
│                   └── data_extraction_rules.xml
├── build.gradle.kts              # Configuración de Gradle a nivel de proyecto
├── settings.gradle.kts           # Configuración de settings de Gradle
├── gradle.properties             # Propiedades de Gradle
├── gradlew                       # Script de Gradle wrapper (Linux/macOS)
├── gradlew.bat                   # Script de Gradle wrapper (Windows)
└── gradle/
    └── wrapper/
        └── gradle-wrapper.properties
```

## Dependencias Principales

- `androidx.core:core-ktx:1.12.0` - Extensiones de Kotlin para AndroidX
- `androidx.appcompat:appcompat:1.6.1` - Compatibilidad con versiones anteriores
- `com.google.android.material:material:1.11.0` - Componentes Material Design
- `androidx.camera:camera-*:1.3.1` - Biblioteca CameraX para acceso a cámara
- `com.journeyapps:zxing-android-embedded:4.3.0` - Integración ZXing para Android
- `com.google.zxing:core:3.5.2` - Núcleo de ZXing para escaneo de códigos

## Notas

- El proyecto está configurado para compilar con SDK 34 y mínimo SDK 21 (Android 5.0+)
- La aplicación requiere permiso de cámara para funcionar
- El proyecto es autocontenido y no requiere Android Studio, solo herramientas de línea de comandos
- El Gradle wrapper está incluido, por lo que no necesitas instalar Gradle por separado
- Los APKs release están optimizados con minificación y resource shrinking
- Los APKs se generan divididos por arquitectura para reducir el tamaño de descarga

## Solución de Problemas

### Error: JAVA_HOME no está configurado
Asegúrate de que la variable de entorno JAVA_HOME esté configurada correctamente y apunte a una instalación válida de JDK.

### Error: ANDROID_HOME no está configurado
Configura la variable de entorno ANDROID_HOME para que apunte a tu instalación de Android SDK.

### Error: Permiso denegado al ejecutar gradlew
En Linux/macOS, asegúrate de que el script tenga permisos de ejecución:
```bash
chmod +x gradlew
```

### Error: No se encuentra el dispositivo
Asegúrate de que tu dispositivo Android esté conectado y tenga el depuración USB habilitada. Verifica con:
```bash
adb devices
```
