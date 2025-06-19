package com.example.mappccc.ui.custom

import android.annotation.SuppressLint
import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.example.mappccc.R
import com.example.mappccc.databinding.ViewCustomSearchEditTextBinding
import com.example.mappccc.ui.base.BaseActivity
import com.example.mappccc.utils.Constant
import com.example.mappccc.utils.extentions.dpToPx
import com.example.mappccc.utils.system.KeyboardUtility
import com.example.mappccc.utils.extentions.setOnSafeClickListener

class SearchCustomEditText @JvmOverloads constructor(
    private val ctx: Context, attrs: AttributeSet? = null
) : FrameLayout(ctx, attrs) {

    private lateinit var binding: ViewCustomSearchEditTextBinding
    private var hint: String = Constant.EMPTY
    private var inputType: Int = 0
        set(value) {
            field = value
            binding.etSearchInput.inputType = value
        }
    var editTextWatcherListener: EditTextWatcher? = null
    private var maxLines: Int? = null
        set(value) {
            field = value
            if (value != null) {
                binding.etSearchInput.maxLines = value
            }
        }
    private var minLines: Int = 0
        set(value) {
            field = value
            binding.etSearchInput.minLines = field
        }
    private var imeOptions: Int? = null
        set(value) {
            field = value
            if (value != null && value != -1) {
                binding.etSearchInput.imeOptions = value
                if (inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE) binding.etSearchInput.setRawInputType(
                    InputType.TYPE_CLASS_TEXT
                )
            }
        }

    private var currentSearchType: Int = SEARCH_TYPE_HOME

    init {
        initBinding()
        initAttrSet(attrs)
        initViews()
        setEventListeners()
    }

    private fun initBinding() {
        binding = ViewCustomSearchEditTextBinding.inflate(LayoutInflater.from(context), this, true)
        this.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    private fun initAttrSet(attrs: AttributeSet?) {
        val a = context.obtainStyledAttributes(attrs, R.styleable.SearchCustomEditText)
        maxLines = a.getInt(R.styleable.SearchCustomEditText_edt_max_lines, Int.MAX_VALUE)
        minLines = a.getInt(R.styleable.SearchCustomEditText_edt_min_lines, 1)
        hint = a.getString(R.styleable.SearchCustomEditText_edt_hint) ?: Constant.EMPTY
        inputType =
            a.getInt(R.styleable.SearchCustomEditText_edt_input_type, InputType.TYPE_CLASS_TEXT)
        imeOptions = a.getInt(R.styleable.SearchCustomEditText_edt_ime_options, -1)
        currentSearchType =
            a.getInt(R.styleable.SearchCustomEditText_edt_search_type, SEARCH_TYPE_HOME)
    }

    private fun initViews() {
        binding.etSearchInput.hint = this.hint
        binding.tilSearchInput.isHintEnabled = false
        applySearchTypeConfiguration()
    }

    private fun applySearchTypeConfiguration() {
        val isEmpty = binding.etSearchInput.text.toString().isEmpty()
        when (currentSearchType) {
            SEARCH_TYPE_HOME -> {
                binding.ivSearchIcon.isVisible = isEmpty
                binding.ivMicIcon.isVisible = true
                binding.ivBackIcon.isVisible = false
                binding.ivCloseIcon.isVisible = !isEmpty

                binding.rlSearchContainer.setBackgroundResource(R.drawable.bg_white_corner_27)
            }

            SEARCH_TYPE_SEARCH -> {
                binding.ivSearchIcon.isVisible = false
                binding.ivMicIcon.isVisible = isEmpty
                binding.ivBackIcon.isVisible = true
                binding.ivCloseIcon.isVisible = !isEmpty

                binding.rlSearchContainer.setBackgroundResource(R.drawable.bg_white_corner_27_border_gray)
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setEventListeners() {
        this.binding.etSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                editTextWatcherListener?.beforeTextChanged(s, start, count, after)
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                editTextWatcherListener?.onTextChange(s, start, before, count)
            }

            override fun afterTextChanged(s: Editable?) {
                if (s == null || s.isBlank()) {
                    editTextWatcherListener?.afterTextChanged(s.toString())
                } else {
                    editTextWatcherListener?.afterTextChanged(s.toString())
                }
            }
        })

        binding.etSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                this.binding.tilSearchInput.clearFocus()
                KeyboardUtility.hideSoftKeyboard(ctx as BaseActivity<*>)
            }
            return@setOnEditorActionListener false
        }
        binding.etSearchInput.setOnTouchListener { v, event ->
            if (v.id == binding.etSearchInput.id) {
                v.parent.requestDisallowInterceptTouchEvent(true)
                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_UP -> v.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            return@setOnTouchListener false
        }

        binding.etSearchInput.setOnFocusChangeListener { _, hasFocus ->
            val currentText = binding.etSearchInput.text.toString()
            binding.ivLeftIcon.isVisible = currentText.isNotEmpty() && !hasFocus
            updateEditTextMargin()
        }

        binding.ivCloseIcon.setOnSafeClickListener {
            binding.etSearchInput.setText(Constant.EMPTY)
        }

        binding.ivBackIcon.setOnSafeClickListener {
            editTextWatcherListener?.onBackListener()
        }
    }

    private fun updateEditTextMargin() {
        val newMarginStart = if (binding.ivLeftIcon.isVisible) {
            FILL_MARGIN_START.dpToPx() // dp
        } else {
            NOT_FILL_MARGIN_START.dpToPx() // dp
        }

        binding.tilSearchInput.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            marginStart = newMarginStart
        }
    }

    fun updateText(text: CharSequence) {
        binding.etSearchInput.setText(text)
    }

    companion object {
        private const val FILL_MARGIN_START = 10
        private const val NOT_FILL_MARGIN_START = 10
        private const val SEARCH_TYPE_HOME = 0x00000000
        private const val SEARCH_TYPE_SEARCH = 0x00000001
    }
}

interface EditTextWatcher {
    fun onTextChange(s: CharSequence?, start: Int, before: Int, count: Int) {}
    fun beforeTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    fun afterTextChanged(s: String?) {}
    fun onBackListener()
}
