package com.devapp.xgame.presentation

import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.fragment.NavHostFragment
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseActivity
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadAnimShowMessageFromTop
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ActivityMainBinding
import com.devapp.xgame.helper.DialogSnackBarUtils
import com.devapp.xgame.helper.FileDownloader
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.Conversation
import com.devapp.xgame.model.FileDownload
import com.devapp.xgame.model.MergeCharacter
import com.devapp.xgame.model.PrankSound
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import com.devapp.xgame.presentation.screen.main.messenger.MessengerViewModel
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : BaseActivity() {
    private val viewModel: MainViewModel by viewModels()
    lateinit var binding: ActivityMainBinding
    val mainNavController by lazy {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        return@lazy navHostFragment.navController
    }
    private var isHomeScreenOpen = false
    private var fakeMessDialogNeedDismiss = false
    private var fakeCallDialogNeedDismiss = false
    private var showFakeMessJob: Job? = null
    private var showFakeCallJob: Job? = null
    private val fakeCallViewModel: FakeCallViewModel by viewModels()
    private val fakeMessViewModel: MessengerViewModel by viewModels()
    private var isFirstShowFakeMessDialog = false
    private var isFirstShowFakeCallDialog = false
    private val handlerShowFakeMessNotice by lazy { Handler(Looper.getMainLooper()) }
    private var currentConversation: Conversation? = null
    private var player: ExoPlayer? = null
    private var isActStop = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        window.statusBarColor = ContextCompat.getColor(
            this, R.color.color_5841B5
        )
        window.navigationBarColor = ContextCompat.getColor(
            this, R.color.color_5841B5
        )

        player = ExoPlayer.Builder(this).build()
        player?.playWhenReady = true
        DialogSnackBarUtils.init(this)
        viewModel.getDataFakeCall(this)
        viewModel.getDataFakeMessenger(this)
        viewModel.getDataPrankSound(this)
        viewModel.getDataSprankeMerge(this)
        binding.layoutMessNotice.rootView.setSingleClick {
            if (mainNavController.currentDestination?.id == R.id.fakeCallWaitFrm) {
                mainNavController.popBackStack()
            }
            currentConversation?.let {
                fakeMessViewModel.conversationData.value = it
                setStatusNeedDismissFakeCallDialog(true)
                mainNavController.navigate(R.id.textingFrm)
                handlerShowFakeMessNotice.removeCallbacksAndMessages(null)
                binding.layoutMessNotice.rootView.loadAnimShowMessageFromTop(false)
            }
        }
        initObserve()
    }

    fun showNativeAd() {
        ADSManager.instance.showSpaceAdsCircle(
            this, binding.loNativeAd, Placement.ADS_SPACE_HOME.txt
        ) { adState ->
            if (adState == AdState.AD_SHOW) {
                binding.viewSpace.stopShimmerAnimation()
                binding.loNativeAd.show()
                binding.viewSpace.show()
            }
            if (adState == AdState.AD_CLICK) {
                binding.loNativeAd.hide()
            }
        }
        showBanner()
    }

    private fun showBanner() {
        ADSManager.instance.showSpaceAdsCircle(
            this,
            binding.viewSpace,
            Placement.ADS_BN_HOME.txt
        ) { adState ->
            if (adState == AdState.AD_SHOW) {
                binding.viewSpace.stopShimmerAnimation()
                binding.viewSpace.show()
            }
        }
    }


    fun showNativeAdView() {
        binding.loNativeAd.show()
        binding.viewSpace.show()
    }

    fun hideNativeAd() {
//        binding.loNativeAd.hide()
        binding.viewSpace.hide()
    }

    fun showViewSpace() {
        binding.viewSpace.show()
    }

    private fun initObserve() {
        viewModel.actionNeedDownloadVideoFakeCall.observe(this) {
            val listFile = arrayListOf<FileDownload>()
            val listGif = arrayListOf<FileDownload>()
            viewModel.dataFakeCall.value?.let {
                for (contact in it) {
                    if (contact.id != null && contact.video != null) {
                        listFile.add(
                            FileDownload(
                                contact.id.toString(),
                                "${contact.video}"
                            )
                        )
                    }
                    if (contact.id != null && !contact.anim.isNullOrEmpty()) {
                        listGif.add(
                            FileDownload(
                                contact.id.toString(),
                                "https://dataresources.online/upload/project/AndroidSpanky/${contact.anim}.gif"
                            )
                        )
                    }
                }
            }

//            val fileDownloader = FileDownloader(this)
//            fileDownloader.downloadFiles(
//                Constants.FOLDER_VIDEO_FAKE_CALL,
//                listFile,
//                Constants.MP4_EXTENSION
//            ) {
//
//            }

            val gifDownloader = FileDownloader(this)
            gifDownloader.downloadFiles(
                Constants.FOLDER_GIF_CALL_WAITING,
                listGif,
                "gif"
            ) {

            }
        }

        viewModel.actionNeedDownloadAudioPrankSound.observe(this) {
            val listFile = arrayListOf<FileDownload>()
            viewModel.prankSoundData.value?.let {
                for (prankSound in it) {
                    if (prankSound.id != null && prankSound.sound?.contains(".wav") == true) {
                        listFile.add(
                            FileDownload(
                                prankSound.id.toString(),
                                "${prankSound.sound}"
                            )
                        )
                    }
                }
            }
            val fileDownloader = FileDownloader(this)
            fileDownloader.downloadFiles(
                Constants.FOLDER_AUDIO_PRANK_SOUND,
                listFile,
                Constants.WAV_EXTENSION
            ) {

            }
        }

        viewModel.actionNeedDownloadVideoSprankeMerge.observe(this) {
            if (viewModel.listOriginalCharacters.isEmpty()) return@observe
            val data = arrayListOf<MergeCharacter>()
            for (item in viewModel.listOriginalCharacters) {
                data.add(item.mergeCharacter)
            }
            if (data.isEmpty()) return@observe
            val listFile = arrayListOf<FileDownload>()
            val listIdVideo = arrayListOf<String>()
            for (item in data) {
                if (!item.video.isNullOrEmpty()) {
                    if (item.video !in listIdVideo) {
                        listIdVideo.add(item.video)
                        listFile.add(
                            FileDownload(
                                item.video,
                                "https://dataresources.online/upload/project/AndroidSpanky/${item.video}.mp4"
                            )
                        )
                    }
                }
            }
            val fileDownloader = FileDownloader(this)
            fileDownloader.downloadFiles(
                Constants.FOLDER_VIDEO_SPRANKE_MERGE,
                listFile,
                Constants.MP4_EXTENSION
            ) {

            }
        }

        mainNavController.addOnDestinationChangedListener { _, destination, _ ->
            val currentDestinationId = destination.id
            fakeMessDialogNeedDismiss = (currentDestinationId == R.id.action_fake_call_dialog
                    || currentDestinationId == R.id.textingFrm
                    || currentDestinationId == R.id.webViewFragment
                    || currentDestinationId == R.id.fakeCallWaitFrm
                    || currentDestinationId == R.id.fakeCallEndedFrm
                    || currentDestinationId == R.id.inFakeCallFrm
                    || currentDestinationId == R.id.sprankeMergeResultFrm)

            fakeCallDialogNeedDismiss = (currentDestinationId == R.id.action_fake_call_dialog
                    || currentDestinationId == R.id.textingFrm
                    || currentDestinationId == R.id.webViewFragment
                    || currentDestinationId == R.id.fakeCallWaitFrm
                    || currentDestinationId == R.id.fakeCallEndedFrm
                    || currentDestinationId == R.id.inFakeCallFrm
                    || currentDestinationId == R.id.sprankeMergeResultFrm)
        }
    }

    fun setHomeOpen(isOpen: Boolean) {
        isHomeScreenOpen = isOpen
    }

    fun setStatusNeedDismissFakeCallDialog(status: Boolean) {
        Log.d("nnnnnnnnnn", "setttttttttttttttttttttt status $status")
        fakeMessDialogNeedDismiss = status
        fakeCallDialogNeedDismiss = status
    }

    private var startTimeShowFakeMessDialog = System.currentTimeMillis()
    private var startTimeShowFakeCallDialog = System.currentTimeMillis()
    private var startTimeShowNoticeFakeMess = 0L
    private var startTimeShowNoticeFakeCall = 0L

    private val contactDefault = Contact(
        "1_Brud",
        "Brud",
        "19107254534",
        "icon_1_Brud",
        "thumb_1_Brud",
        "https://dataresources.online/upload/project/AndroidSpanky/video_1_Brud.mp4",
        "anim_1_Brud.json",
        isReward = false,
        isPremium = false
    )

    fun setStartTimeShowFakeCall() {
        startTimeShowNoticeFakeCall = System.currentTimeMillis()
    }

    fun setStartTimeShowFakeMessDialog(time: Long) {
        startTimeShowFakeMessDialog = time
    }

    fun setStartTimeShowFakeCallDialog(time: Long) {
        startTimeShowFakeCallDialog = time
    }

    fun showNoticeFakeMess(deltaTimeShow: Long) {
        if (!viewModel.cfShowNoticeFakeMess.turnOn) return
        showFakeMessJob?.cancel()
        showFakeMessJob = lifecycleScope.launch {
            if ((System.currentTimeMillis() - startTimeShowNoticeFakeMess) / 1000 < viewModel.cfShowNoticeFakeMess.showDeltaTime) {
                Log.d("nnnnnnnnnn", "not enough delta time")
                delay(2000)
                showNoticeFakeMess(100L)
                return@launch
            }
            if (fakeMessDialogNeedDismiss) {
                Log.d("nnnnnnnnnn", "fakeCallDialogNeedDismiss")
                delay(2000)
                showNoticeFakeMess(1000L)
                return@launch
            }
            if (!isFirstShowFakeMessDialog) {
                if (((System.currentTimeMillis() - startTimeShowFakeMessDialog) / 1000) >= viewModel.cfShowNoticeFakeMess.showAfterTime) {
                    isFirstShowFakeMessDialog = true
                    startTimeShowNoticeFakeMess = System.currentTimeMillis()
                    showFakeMessNotice()
                    showNoticeFakeMess(viewModel.cfShowNoticeFakeMess.showDeltaTime * 1000L)
                    return@launch
                }
                delay(2000)
                showNoticeFakeMess(viewModel.cfShowNoticeFakeMess.showDeltaTime * 1000L)
                return@launch
            }
            Log.d("nnnnnnnnnn", "show notice --------- $deltaTimeShow")
            delay(deltaTimeShow)
            Log.d("nnnnnnnnnn", "check before show $fakeMessDialogNeedDismiss")
            if (fakeMessDialogNeedDismiss) {
                Log.d("nnnnnnnnnn", "fakeCallDialogNeedDismiss 2")
                showNoticeFakeMess(3000L)
                return@launch
            }
            startTimeShowNoticeFakeMess = System.currentTimeMillis()
            showFakeMessNotice()
            showNoticeFakeMess(viewModel.cfShowNoticeFakeMess.showDeltaTime * 1000L)
        }
    }

    fun showNoticeFakeCall(deltaTimeShow: Long) {
        if (!viewModel.cfShowNoticeFakeCall.turnOn) return
        showFakeCallJob?.cancel()
        showFakeCallJob = lifecycleScope.launch {
            if ((System.currentTimeMillis() - startTimeShowNoticeFakeCall) / 1000 < viewModel.cfShowNoticeFakeCall.showDeltaTime) {
                Log.d("aaaaaaaaa", "not enough delta time")
                delay(2000)
                showNoticeFakeCall(100L)
                return@launch
            }
            if (fakeCallDialogNeedDismiss) {
                Log.d("aaaaaaaaa", "fakeCallDialogNeedDismiss")
                delay(2000)
                showNoticeFakeCall(1000L)
                return@launch
            }
            if (!isFirstShowFakeCallDialog) {
                if (((System.currentTimeMillis() - startTimeShowFakeCallDialog) / 1000) >= viewModel.cfShowNoticeFakeCall.showAfterTime) {
                    isFirstShowFakeCallDialog = true
                    startTimeShowNoticeFakeCall = System.currentTimeMillis()
                    showFakeCallDialog()
                    showNoticeFakeCall(viewModel.cfShowNoticeFakeCall.showDeltaTime * 1000L)
                    return@launch
                }
                delay(2000)
                showNoticeFakeCall(viewModel.cfShowNoticeFakeCall.showDeltaTime * 1000L)
                return@launch
            }
            Log.d("aaaaaaaaa", "show notice --------- $deltaTimeShow")
            delay(deltaTimeShow)
            Log.d("aaaaaaaaa", "check before show $fakeCallDialogNeedDismiss")
            if (fakeCallDialogNeedDismiss) {
                Log.d("aaaaaaaaa", "fakeCallDialogNeedDismiss 2")
                showNoticeFakeCall(3000L)
                return@launch
            }
            startTimeShowNoticeFakeCall = System.currentTimeMillis()
            showFakeCallDialog()
            showNoticeFakeCall(viewModel.cfShowNoticeFakeCall.showDeltaTime * 1000L)
        }
    }

    private fun showFakeCallDialog() {
        fakeCallViewModel.contact.value =
            viewModel.dataFakeCall.value?.let { getValidFakeCallData(it).random() }
                ?: contactDefault
        fakeCallViewModel.fakeCallType.value = FakeCallType.TYPE_VIDEO
        fakeCallViewModel.actionFromFakeCallDialog = true
        mainNavController.navigate(R.id.action_fake_call_dialog)
    }

    fun getValidFakeCallData(data: List<Contact>): List<Contact> {
        val regex = Regex("(?<!\\d)(${(1..43).joinToString("|")})(?!\\d)")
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

    fun getValidFakeMessData(data: List<Conversation>): List<Conversation> {
        val regex = Regex("(?<!\\d)(${(1..34).joinToString("|")})(?!\\d)")
        val listSpranke = data.filter { regex.containsMatchIn(it.id) }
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

    fun getValidPrankSoundData(data: List<PrankSound>): List<PrankSound> {
        val regex = Regex("(?<!\\d)(${(1..19).joinToString("|")})(?!\\d)")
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

    private fun showFakeMessNotice() {
        currentConversation =
            viewModel.dataFakeMessenger.value?.let { getValidFakeMessData(it).random() }
        currentConversation?.let {
            val rawUri = Uri.parse("android.resource://$packageName/${R.raw.messenger_sound}")
            play(rawUri.toString())
            loadImageFromAsset("messenger/icon/${it.image}.png", binding.layoutMessNotice.icon)
            it.id.let { id ->
                binding.layoutMessNotice.notice.text =
                    fakeMessViewModel.getFirstMessageOfConversation(id)
            }
            binding.layoutMessNotice.rootView.loadAnimShowMessageFromTop(true)
            handlerShowFakeMessNotice.removeCallbacksAndMessages(null)
            handlerShowFakeMessNotice.postDelayed({
                binding.layoutMessNotice.rootView.loadAnimShowMessageFromTop(false)
            }, 3000)
        }
    }

    private fun play(url: String) {
        try {
            if (isActStop) return
            val uri = Uri.parse(url)
            val mediaItem = MediaItem.fromUri(uri)
            player?.setMediaItem(mediaItem)
            player?.prepare()
            player?.play()
            player?.repeatMode = Player.REPEAT_MODE_OFF
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    viewModel.changeVolume.call()
                }

                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    viewModel.changeVolume.call()
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onResume() {
        super.onResume()
        isActStop = false
    }

    override fun onStop() {
        super.onStop()
        isActStop = true
        player?.stop()
    }

    override fun onDestroy() {
        handlerShowFakeMessNotice.removeCallbacksAndMessages(null)
        player?.release()
        super.onDestroy()
    }

}
