package com.example.voice

enum class VoiceMode {
    OFF,
    ON,
    CONTINUOUS,
    WAKE_WORD,
    PUSH_TO_TALK;

    val isEnabled: Boolean
        get() = this != OFF
}

enum class WakeState {
    DISABLED,
    WAITING,
    DETECTED,
    CAPTURING_COMMAND,
    PROCESSING,
    ERROR
}

enum class MicState {
    OFF,
    STARTING,
    LISTENING,
    PROCESSING,
    SPEAKING,
    RESTARTING,
    ERROR
}

