package com.yamichi.recognizer;

import android.content.Context;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.content.Intent;

import static com.unity3d.player.UnityPlayer.UnitySendMessage;

import java.util.ArrayList;

public class NativeSpeechRecognizer {
    Intent intent;
    SpeechRecognizer recognizer;
    //static public void StartRecognizer(Context context, final String callbackTarget, final String callbackMethod)
    public void Initialize(Context context, final String callbackTarget, final String callbackMethod)
    {
        intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.getPackageName());
        // 途中結果も受け取る
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        // 受け取る結果を1つにする
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

        recognizer = SpeechRecognizer.createSpeechRecognizer(context);
        recognizer.setRecognitionListener(new RecognitionListener()
        {
            @Override
            public void onReadyForSpeech(Bundle params)
            {
                // On Ready for speech.
                UnitySendMessage(callbackTarget, callbackMethod, "onReadyForSpeech");
            }

            @Override
            public void onBeginningOfSpeech()
            {
                // On begining of speech.
                UnitySendMessage(callbackTarget, callbackMethod, "OnBeginningOfSpheech");
            }

            @Override
            public void onRmsChanged(float rmsdB)
            {
                // On Rms changed.
                UnitySendMessage(callbackTarget, callbackMethod, "onRmsChanged");
            }

            @Override
            public void onBufferReceived(byte[] buffer)
            {
                // On buffer received.
                UnitySendMessage(callbackTarget, callbackMethod, "onBufferReceived");
            }

            @Override
            public void onEndOfSpeech()
            {
                // On end of speech.
                UnitySendMessage(callbackTarget, callbackMethod, "onEndOfSpeech");
            }

            @Override
            public void onError(int error)
            {
                String str = "";
                switch (error){
                    case SpeechRecognizer.ERROR_AUDIO:
                        str = "Audio recording error";
                        break;
                    case SpeechRecognizer.ERROR_CLIENT:
                        str = "Other client side errors";
                        break;
                    case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                        str = "Insufficient permissions";
                        break;
                    case SpeechRecognizer.ERROR_NETWORK:
                        str = "Network related errors";
                        break;
                    case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                        str = "Network operation timed out";
                        break;
                    case SpeechRecognizer.ERROR_NO_MATCH:
                        str = "No recognition result matched";
                        break;
                    case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                        str = "RecognitionService busy";
                        break;
                    case SpeechRecognizer.ERROR_SERVER:
                        str = "Server sends error status";
                        break;
                    case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                        str = "No speech input";
                        break;
                }
                // On error.
                UnitySendMessage(callbackTarget, callbackMethod, "onError\n" + error + "\n" + str);
            }

            @Override
            public void onResults(Bundle results)
            {
                // On results.
                String str = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).get(0);
                UnitySendMessage(callbackTarget, callbackMethod, "onResults\n" + str);
            }

            @Override
            public void onPartialResults(Bundle partialResults)
            {
                // On partial results.
                String str = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).get(0);
                UnitySendMessage(callbackTarget, callbackMethod, "onPartialResults\n" + str);
            }

            @Override
            public void onEvent(int eventType, Bundle params)
            {
                // On event.
                UnitySendMessage(callbackTarget, callbackMethod, "onEvent");
            }
        });

    }

    public void startRecognizer(){
        if (recognizer != null){
            recognizer.startListening(intent);
        }
    }

    public void stopRecognizer(){
        if (recognizer != null){
            recognizer.stopListening();
        }
    }
}
