# Android Speech Recognizer Unity

Unity から Android 標準の `SpeechRecognizer` API を呼び出すための Android ライブラリです。

このライブラリは Android 側で音声認識を開始し、認識イベント、途中結果、最終結果、エラーを `UnityPlayer.UnitySendMessage` 経由で Unity の GameObject に通知します。

## 構成

```text
.
├── recognizer/
│   ├── libs/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/yamichi/recognizer/NativeSpeechRecognizer.java
├── build.gradle
├── settings.gradle
└── gradle/
```

主なモジュールは `recognizer` です。Unity の `UnityPlayer.UnitySendMessage` をコンパイル時に参照するため、ローカル環境では `recognizer/libs/classes.jar` が必要です。

`classes.jar` は Unity 由来のバイナリなので、この public リポジトリには含めません。各自の Unity インストールまたは Unity で生成した Android プロジェクトから取得して配置してください。AAR 出力時にはこの JAR は同梱しない設定になっています。

## 要件

- Android Studio または Android Gradle Plugin が利用できる環境
- Android SDK 33
- Gradle Wrapper 付属
- Unity Android ビルド環境
- `recognizer/libs/classes.jar`

現在の設定では `minSdk` / `targetSdk` / `compileSdk` は 33 です。

## Unity classes.jar の配置

ビルド前に Unity の `classes.jar` を以下へ配置します。

```text
recognizer/libs/classes.jar
```

この JAR は `UnityPlayer.UnitySendMessage` のコンパイル参照にだけ使います。public リポジトリにはコミットしないでください。

## ビルド

PowerShell では以下を実行します。

```powershell
.\gradlew.bat :recognizer:assembleRelease
```

Debug AAR を作る場合:

```powershell
.\gradlew.bat :recognizer:assembleDebug
```

出力先:

```text
recognizer/build/outputs/aar/
```

## Unity への配置

生成された AAR を Unity プロジェクトの以下のような場所へ配置します。

```text
Assets/Plugins/Android/recognizer-release.aar
```

Unity 側では Android のマイク権限が必要です。必要に応じて Unity 側の AndroidManifest またはランタイム権限リクエストを設定してください。

## Android 権限

ライブラリ側の `AndroidManifest.xml` では以下を宣言しています。

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.INTERNET" />
```

また、Android 11 以降のパッケージ可視性に対応するため、`android.speech.RecognitionService` の `queries` も定義しています。

## Unity からの呼び出し例

```csharp
using UnityEngine;

public class SpeechRecognizerBridge : MonoBehaviour
{
    private AndroidJavaObject recognizer;

    void Start()
    {
        using var unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
        using var activity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");

        recognizer = new AndroidJavaObject("com.yamichi.recognizer.NativeSpeechRecognizer");
        recognizer.Call("Initialize", activity, gameObject.name, nameof(OnSpeechRecognizerMessage));
    }

    public void StartRecognizer()
    {
        recognizer?.Call("startRecognizer");
    }

    public void StopRecognizer()
    {
        recognizer?.Call("stopRecognizer");
    }

    public void OnSpeechRecognizerMessage(string message)
    {
        Debug.Log(message);
    }
}
```

## コールバック

Android 側から Unity へは、`Initialize` に渡した `callbackTarget` と `callbackMethod` に対して文字列が送られます。

主なメッセージ:

```text
onReadyForSpeech
OnBeginningOfSpheech
onRmsChanged
onBufferReceived
onEndOfSpeech
onPartialResults
onResults
onError
onEvent
```

結果とエラーは改行区切りで送られます。

途中結果:

```text
onPartialResults
認識された途中テキスト
```

最終結果:

```text
onResults
認識されたテキスト
```

エラー:

```text
onError
エラーコード
エラー説明
```

## NativeSpeechRecognizer API

### Initialize

```java
public void Initialize(Context context, String callbackTarget, String callbackMethod)
```

`SpeechRecognizer` を初期化し、Unity へのコールバック先を設定します。

### startRecognizer

```java
public void startRecognizer()
```

音声認識を開始します。

### stopRecognizer

```java
public void stopRecognizer()
```

音声認識を停止します。

## 注意点

- `recognizer/libs/classes.jar` はローカル専用のコンパイル依存です。public リポジトリには含めません。
- Android の音声認識サービスが端末に存在しない場合、認識は利用できません。
- マイク権限が許可されていない場合、`ERROR_INSUFFICIENT_PERMISSIONS` が返る可能性があります。
- `OnBeginningOfSpheech` は現在の実装上のコールバック文字列です。Unity 側ではこの文字列に合わせて処理してください。
- `onResults` / `onPartialResults` は認識結果リストの先頭を Unity に返します。
- ライブラリは Unity 連携前提のため、Android 単体サンプルアプリは含めていません。
