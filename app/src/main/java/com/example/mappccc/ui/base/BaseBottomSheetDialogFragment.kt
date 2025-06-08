package com.example.mappccc.ui.base

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.activity.OnBackPressedCallback
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LifecycleObserver
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

abstract class BaseBottomSheetDialogFragment<B : ViewDataBinding> :
    BottomSheetDialogFragment(), LifecycleObserver {

    protected lateinit var binding: B

    open val isFullScreen: Boolean = false

    open val isDragging: Boolean = false

    open val dimAmount: Float = DEFAULT_DIM_AMOUT

    open val isCancelableOnTouchOutSide: Boolean = false
    open val isCancel: Boolean = true
    open val animId: Int = -1
    open val styleResId: Int? = null
    open val isDraggable: Boolean = true
    open val peekHeight: Int? = null
    open val skipCollapsed: Boolean = true

    open val onScrollFinished: ((isButtonClicked: Boolean) -> Unit)? = null
    open val onExpanded: (() -> Unit)? = null
    open val onCollapsed: (() -> Unit)? = null

    open var isDismissCalled: Boolean? = null

    override fun getTheme(): Int {
        return styleResId ?: super.getTheme()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setCanceledOnTouchOutside(isCancelableOnTouchOutSide)
            setCancelable(isCancel)
            window?.attributes?.run {
                dimAmount = this@BaseBottomSheetDialogFragment.dimAmount
                flags = flags.or(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            }
            setOnShowListener {
                val bottomSheetDialog = it as BottomSheetDialog
                val parentLayout =
                    bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                parentLayout?.let { view ->
                    view.setBackgroundColor(Color.TRANSPARENT)
                    val behavior = BottomSheetBehavior.from(view)
                    behavior.skipCollapsed = skipCollapsed
                    if (peekHeight != null) {
                        behavior.peekHeight = peekHeight as Int
                    } else {
                        behavior.peekHeight = BottomSheetBehavior.PEEK_HEIGHT_AUTO
                    }
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                    behavior.isDraggable = isDraggable
                    behavior.addBottomSheetCallback(object :
                        BottomSheetBehavior.BottomSheetCallback() {
                        override fun onStateChanged(
                            bottomSheet: View,
                            newState: Int
                        ) {
                            when (newState) {
                                BottomSheetBehavior.STATE_HIDDEN -> {
                                    onScrollFinished?.invoke(false)
                                }

                                BottomSheetBehavior.STATE_EXPANDED -> {
                                    activity?.supportFragmentManager?.setFragmentResult(
                                        BOTTOM_SHEET_REQUEST_EXPANDED_KEY,
                                        bundleOf(),
                                    )
                                    onExpanded?.invoke()
                                }

                                BottomSheetBehavior.STATE_COLLAPSED -> {
                                    onCollapsed?.invoke()
                                }

                                else -> {}
                            }
                        }

                        override fun onSlide(
                            bottomSheet: View,
                            slideOffset: Float
                        ) {
                            // Do nothing
                        }

                    })
                }

                val coordinator =
                    findViewById<View>(com.google.android.material.R.id.coordinator) as CoordinatorLayout
                coordinator.findViewById<View>(com.google.android.material.R.id.touch_outside)
                    .setOnClickListener {
                        if (isCancel && isShowing && isCancelableOnTouchOutSide) {
                            onTouchOutSide()
                        }
                    }
            }
        }
    }

    open fun onTouchOutSide() {
        dismiss()
    }

    open fun initData() {
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            initData()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        setContentView(inflater, getLayoutResId(), container)
        initViews()
        initActions()
        startRootAnimations()
        return binding.root
    }

    open fun startRootAnimations() {
        if (animId != -1) {
            binding.root.startAnimation(AnimationUtils.loadAnimation(requireContext(), animId))
        }
    }

    open fun initActions() {
    }

    override fun onAttach(context: Context) {
        lifecycle.addObserver(this)
        super.onAttach(context)
    }

    override fun onDetach() {
        super.onDetach()
        lifecycle.addObserver(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initObservers()
        setDialogSize()
        (dialog as? BottomSheetDialog)?.onBackPressedDispatcher?.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(isCancel) {
                override fun handleOnBackPressed() {
                    if (isCancel) {
                        this@BaseBottomSheetDialogFragment.onBackPressed()
                    }
                }
            },
        )
    }

    open fun initObservers() {
    }

    open fun onBackPressed() {
        dismiss()
    }

    protected open fun setContentView(
        inflater: LayoutInflater,
        layoutResID: Int,
        container: ViewGroup?
    ) {
        binding = DataBindingUtil.inflate(inflater, layoutResID, container, false)
    }

    protected abstract fun getLayoutResId(): Int

    protected open fun initViews() {}

    override fun onDismiss(dialog: DialogInterface) {
        isDismissCalled = true
        super.onDismiss(dialog)
    }

    private fun setDialogSize(
        width: Int = ViewGroup.LayoutParams.MATCH_PARENT,
        height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
    ) {
        dialog?.window?.setLayout(width, height)
    }

    companion object {
        private const val DEFAULT_DIM_AMOUT = .8f
        const val BOTTOM_SHEET_REQUEST_EXPANDED_KEY = "BOTTOM_SHEET_REQUEST_EXPANDED_KEY"
    }
}