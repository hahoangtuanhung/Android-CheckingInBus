package com.devapp.xgame.presentation

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.SingleLiveData
import com.devapp.xgame.common.getJsonFromAssets
import com.devapp.xgame.model.CFShowNoticeFakeCall
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.Conversation
import com.devapp.xgame.model.MainCharacter
import com.devapp.xgame.model.PairCharacter
import com.devapp.xgame.model.PrankSound
import com.devapp.xgame.model.response.ConversationResponse
import com.devapp.xgame.presentation.repository.PrankSoundRepository
import com.devapp.xgame.presentation.screen.main.fakecall.PrankSoundState
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val prankSoundRepository: PrankSoundRepository) :
    ViewModel() {
    val changeVolume = SingleLiveData<Unit?>()
    val actionNeedDownloadVideoFakeCall = SingleLiveData<Unit?>()
    val actionNeedDownloadAudioPrankSound = SingleLiveData<Unit?>()
    val actionNeedDownloadVideoSprankeMerge = SingleLiveData<Unit?>()
    var btnCloseFullIntroSize = 18

    //prank sound
    val prankSoundData = MutableLiveData<List<PrankSound>>().apply { value = null }

    val getDataPrankState = MutableLiveData<PrankSoundState>()

    //fake call
    val dataFakeCall = MutableLiveData<List<Contact>>().apply { value = null }
    val getDataFakeCallSate = MutableLiveData<PrankSoundState>()

    //fake messenger
    val dataFakeMessenger = MutableLiveData<List<Conversation>?>()

    // spranke merge
    val dataSprankeMerge = MutableLiveData<List<MainCharacter>?>()
    var listOriginalCharacters = mutableListOf<PairCharacter>()
    var listCharactersRandom = mutableListOf<PairCharacter>()
    var urlSprankeMerge = ""

    // cf show notice fake mess, fake call
    var cfShowNoticeFakeMess = CFShowNoticeFakeCall()
    var cfShowNoticeFakeCall = CFShowNoticeFakeCall()
    var isInitShowNotice = false

    fun getDataPrankSound(context: Context) {
        getJsonFromAssets(context, "pranksound/prank_sound.json")?.let {
            prankSoundData.value = Gson().fromJson(it, Array<PrankSound>::class.java).toList()
            actionNeedDownloadAudioPrankSound.call()
        }
    }

    fun getDataFakeCall(context: Context) {
        getJsonFromAssets(context, "fakecall/fake_call.json")?.let {
            val data = Gson().fromJson(it, Array<Contact>::class.java).toList()
            val dataSort =
                data.sortedWith(compareByDescending<Contact> { ct -> !ct.anim.isNullOrEmpty() }.thenBy { ct -> ct.anim })
            dataFakeCall.value = data
            actionNeedDownloadVideoFakeCall.call()
        }
    }

    fun getDataFakeMessenger(context: Context) {
        getJsonFromAssets(context, "messenger/conversations.json")?.let {
            val conversationResponse = Gson().fromJson(it, ConversationResponse::class.java)
            dataFakeMessenger.value = conversationResponse.conversationsList
        }
    }

    fun getDataSprankeMerge(context: Context) {
        getJsonFromAssets(context, "sprankemerge/sprankemerge.json")?.let {
            dataSprankeMerge.value = Gson().fromJson(it, Array<MainCharacter>::class.java).toList()
        }
    }

    fun getUniqueCharacterPairs(context: Context) {
        getJsonFromAssets(context, "sprankemerge/sprankemerge.json")?.let { jsonString ->
            val data = Gson().fromJson(jsonString, Array<MainCharacter>::class.java).toList()
            val characters = getValidMergeData(data)
            val uniquePairs = mutableSetOf<Set<String>>()
            val result = mutableListOf<PairCharacter>()
            for (root in characters) {
                if (root.mergeCharacters.isNullOrEmpty()) return
                for (merged in root.mergeCharacters) {
                    if (root.id.isNullOrEmpty() || merged.id.isNullOrEmpty()) return
                    val pairSet = setOf(root.id, merged.id)
                    if (pairSet !in uniquePairs) {
                        uniquePairs.add(pairSet)
                        result.add(PairCharacter(root, merged))
                    }
                }
            }
            listOriginalCharacters.clear()
            listOriginalCharacters.addAll(result)
            listCharactersRandom.clear()
            listCharactersRandom.addAll(result)
            actionNeedDownloadVideoSprankeMerge.call()
        }
    }

    fun getCharacterRandom(): PairCharacter? {
        if (listCharactersRandom.isEmpty()) return null
        val pairCharacter = listCharactersRandom.random()
        listCharactersRandom.remove(pairCharacter)
        if (listCharactersRandom.isEmpty()) {
            listCharactersRandom.clear()
            listCharactersRandom.addAll(listOriginalCharacters)
        }
        return pairCharacter
    }

    private fun getValidMergeData(data: List<MainCharacter>): List<MainCharacter> {
        val regex = Regex("(?<!\\d)(${(1..28).joinToString("|")})(?!\\d)")
        val listSpranke = data.filter { it.id?.let { id -> regex.containsMatchIn(id) } == true }
        val showSprankeAfterTime =
            PreferenceHelper.getInstance().get(Constants.SHOW_SPRANKE_AFTER_TIME, 100000000)
        val countShowFakeCall =
            PreferenceHelper.getInstance().get(Constants.COUNT_SHOW_FAKE_CALL, 0)
        return if (countShowFakeCall < showSprankeAfterTime) {
            data - listSpranke.toSet()
        } else {
            data
        }
    }

}