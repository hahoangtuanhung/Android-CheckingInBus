package com.devapp.xgame.common

object Constants {
    const val PRANK_SOUND_CATEGORIES_KEY = "mobile_app_code"
    const val PREFERENCE_NAME = "prank_sound_ai"

    object Inject {
        const val API = "API"
        const val VOICE_CHANGER = "VOICE_CHANGER"
        const val VOICE_CHANGER_URL = "https://prod.vca.bralyvn.com/"
    }
//    object Ghibli{
//        const val
//    }

    object Event {
        const val SPLASH_SCREEN = "splash_screen"
        const val LANGUAGE_SCREEN = "language_screen"
        const val INTRO1_SCREEN = "intro1_screen"
        const val INTRO2_SCREEN = "intro2_screen"
        const val INTRO3_SCREEN = "intro3_screen"
        const val HOME_SCREEN = "home_screen"
        const val BTN_APPLY = "btn_apply"

        const val HOME_FAKE_CALL_CLICK = "home_fake_call_click"
        const val HOME_FAKE_MESS_CLICK = "home_fake_mess_click"
        const val HOME_PRANK_SOUND_CLICK = "home_prank_sound_click"
        const val HOME_SPRANKE_MERGE_CLICK = "home_spranke_merge_click"
        const val FAKE_CALL_SCREEN = "fake_call_screen"
        const val FAKE_MESS_SCREEN = "fake_mess_screen"
        const val PRANK_SOUND_SCREEN = "prank_sound_screen"
        const val SPRANKE_MERGE_SCREEN = "spranke_merge_screen"
        const val SPRANKE_MERGE_RESULT_SCREEN = "spranke_merge_result_screen"
    }

    object FakeCallType {
        const val MONSTER = "Monster"
        const val SQUID_GAME = "Squid Game"
        const val SPRANKE = "Sprankee"
        const val CELEBRITY = "Celebrity"
    }

    object ADS {
        const val BIGO_APP_ID = "BIGO_APP_ID"

        const val ADS_NETWORK = "ADS_NETWORK"
        const val ADS_STEP_SHOW = "ADS_STEP_SHOW"
        const val OPEN_DELTA_TIME = "OPEN_DELTA_TIME"
        const val AD_PLACEMENT = "AD_PLACEMENT"
        const val FULL_TRENDING_STEP_SHOW = "FULL_TRENDING_STEP_SHOW"
        const val IS_SHOW_NATIVE_BANNER = "IS_SHOW_NATIVE_BANNER"
        const val NT_CL_OVER_BUTTON_RECORD = "NT_CL_OVER_BUTTON_RECORD"
        const val BTN_CLOSE_FULL_INTRO_SIZE = "BTN_CLOSE_FULL_INTRO_SIZE"


        const val BANNER_MREC_UNIT_ID = "BANNER_MREC_UNIT_ID"
        const val BANNER_MREC_CLOSE = "BANNER_MREC_CLOSE"

        const val OPEN_SPLASH_UNIT_ID = "OPEN_SPLASH_UNIT_ID"
        const val OPEN_SPLASH_CLOSE = "OPEN_SPLASH_CLOSE"
        const val IS_SHOW_INTER_SPLASH = "IS_SHOW_INTER_SPLASH"

        const val IS_SHOW_BANNER_AFTER_COLLAPSE = "IS_SHOW_BANNER_AFTER_COLLAPSE"
        const val IS_CONFIG_UI_NATIVE = "IS_CONFIG_UI_NATIVE"
        const val NATIVE_BACKGROUND_COLOR = "NATIVE_BACKGROUND_COLOR"

        const val IS_SHOW_ADS_BEFORE_CONFIG = "IS_SHOW_ADS_BEFORE_CONFIG"

        const val IS_SHOW_INTER_RESUME = "IS_SHOW_INTER_RESUME"
        const val IS_SHOW_INTRO_3 = "IS_SHOW_INTRO_3"

    }

    object RetrofitHeader {
        const val USER_AGENT = "USER_AGENT"
        const val DEVICE_ID = "DEVICE_ID"
        const val DEVICE_SESSION_ID = "DEVICE_SESSION_ID"
        const val APP_VERSION = "APP_VERSION"
        const val X_LANG = "X_LANG"
    }

    object ActionSendMail {
        const val RECIPIENT_EMAIL = "test@gmail.com"
        const val MAIL_TO = "mailto:"
        const val INTENT_TITLE = "Choose an Email client :"
    }

    object ActionRate {
        const val RATE_ENABLE = "RATE_ENABLE"
        const val GAVE_GOOD_RATED = "GAVE_GOOD_RATED"
    }

    object RemoteConfig {
        const val CF_SHOW_LANGUAGE = "CF_SHOW_LANGUAGE"
    }

    const val ACCESS_TOKEN = "ACCESS_TOKEN"
    const val AC_TOKEN = ""
    const val FOLDER_VIDEO_FAKE_CALL = "FakeCallVideos"
    const val FOLDER_GIF_CALL_WAITING = "GifCallWaiting"
    const val FOLDER_AUDIO_PRANK_SOUND = "PrankSoundAudios"
    const val FOLDER_VIDEO_SPRANKE_MERGE = "SprankeMergeVideos"
    const val FOLDER_VOICE_CHANGER_TEMP = "VoiceChangerTemp"
    const val FOLDER_VOICE_CHANGER_VIDEO_TARGET = "VoiceChangerVideoTarget"
    const val FOLDER_VOICE_CHANGER_AUDIO_TARGET = "VoiceChangerAudioTarget"
    const val FOLDER_TTS_TARGET = "TTSTarget"

    const val RATE_ENABLE = "RATE_ENABLE"
    const val GAVE_GOOD_RATED = "GAVE_GOOD_RATED"

    const val MP4_EXTENSION = "mp4"
    const val MP3_EXTENSION = "mp3"
    const val WAV_EXTENSION = "wav"

    const val LANGUAGE_CODE = "LANGUAGE_CODE"
    const val LANGUAGE_NAME = "LANGUAGE_NAME"
    const val URL_TERM_AND_POLICY = "https://gianghastudio.online/policy"
    const val IS_NEED_SHOW_SPLASH_LOADING = "THE_FIRST_APP_OPEN"
    const val TO_HOME_COUNT = "TO_HOME_COUNT"
    const val ITEMS_SOUND_REWARD = "ITEMS_SOUND_REWARD"

    // native full
    const val THE_FIRST_SHOW_NT_FULL = "THE_FIRST_SHOW_NT_FULL"
    const val COUNT_SHOW_NT_FULL = "COUNT_SHOW_NT_FULL"
    const val NT_FULL_CLOSE_BTN_SIZE = "NT_FULL_CLOSE_BTN_SIZE"
    const val NT_FULL_SPLASH_CLOSE_BTN_SIZE = "NT_FULL_SPLASH_CLOSE_BTN_SIZE"
    const val NT_COLLAPSE_BTN_SIZE = "NT_COLLAPSE_BTN_SIZE"
    const val NT_FULL_CLICK_RATE = "NT_FULL_CLICK_RATE"

    const val MIN_AWAIT_TIME = "MIN_AWAIT_TIME"
    const val MAX_AWAIT_TIME = "MAX_AWAIT_TIME"
    const val IS_SKIP_INTRO = "IS_SKIP_INTRO"
    const val IS_SKIP_LANGUAGE = "IS_SKIP_LANGUAGE"
    const val TIME_OPEN = "TIME_OPEN"

    const val NATIVE_INTRO_LOADED = "NATIVE_INTRO_LOADED"
    const val OPEN_SPLASH_LOADED = "OPEN_SPLASH_LOADED"
    const val NT_LANGUAGE_LOADED = "NT_LANGUAGE_LOADED"

    const val CF_NOTICE_FAKE_MESS = "CF_NOTICE_FAKE_MESS"
    const val SHOW_RATE_ENABLE = "SHOW_RATE_ENABLE"
    const val CF_NOTICE_FAKE_CALL = "CF_NOTICE_FAKE_CALL"
    const val SHOW_SPRANKE_AFTER_TIME = "SHOW_SPRANKE_AFTER_TIME"
    const val COUNT_SHOW_FAKE_CALL = "COUNT_SHOW_FAKE_CALL"

    const val CONFIG_CHARACTER_REWARDED = "CONFIG_CHARACTER_REWARDED"
    const val LIST_REWARDED_SHOWED = "LIST_REWARDED_SHOWED"
    const val IS_SHOW_CELEBRITY = "IS_SHOW_CELEBRITY"
}