package com.example.mappccc.ui.common

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.FragmentManager
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.home.model.BottomSheetType
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.material.bottomsheet.BottomSheetBehavior

/**
 * Builder pattern để tạo và quản lý Bottom Sheet một cách linh hoạt.
 * Cho phép cấu hình Bottom Sheet theo nhu cầu cụ thể.
 */
class BottomSheetBuilder private constructor() {

    private var fragmentManager: FragmentManager? = null
    private var bottomSheetContainer: LinearLayout? = null
    private var bottomSheetContentContainerId: Int = 0
    private var fragmentFactoryMap: Map<BottomSheetType, (Bundle?) -> BaseFragment<*>>? = null
    private var onBottomSheetHidden: (() -> Unit)? = null
    private var onBottomSheetShown: (() -> Unit)? = null
    private var onBottomSheetCollapsed: (() -> Unit)? = null
    private var onBottomSheetExpanded: ((View, BottomSheetType?) -> Unit)? = null
    private var onBottomSheetSlide: ((View, Float, BottomSheetType?) -> Unit)? = null
    private var isHideable: Boolean = true
    private var isFitToContents: Boolean = true
    private var initialState: Int = BottomSheetBehavior.STATE_HIDDEN
    private var peekHeight: Int = BottomSheetBehavior.PEEK_HEIGHT_AUTO
    private var skipCollapsed: Boolean = false
    private var maxHeight: Int = -1

    companion object {
        /**
         * Tạo một instance mới của BottomSheetBuilder
         */
        fun create(): BottomSheetBuilder = BottomSheetBuilder()
    }

    /**
     * Thiết lập FragmentManager cho Bottom Sheet
     */
    fun setFragmentManager(fragmentManager: FragmentManager): BottomSheetBuilder {
        this.fragmentManager = fragmentManager
        return this
    }

    /**
     * Thiết lập container của Bottom Sheet
     */
    fun setBottomSheetContainer(container: LinearLayout): BottomSheetBuilder {
        this.bottomSheetContainer = container
        return this
    }

    /**
     * Thiết lập ID của FragmentContainerView
     */
    fun setContentContainerId(containerId: Int): BottomSheetBuilder {
        this.bottomSheetContentContainerId = containerId
        return this
    }

    /**
     * Thiết lập factory map để tạo fragment
     */
    fun setFragmentFactory(factoryMap: Map<BottomSheetType, (Bundle?) -> BaseFragment<*>>): BottomSheetBuilder {
        this.fragmentFactoryMap = factoryMap
        return this
    }

    /**
     * Thiết lập callback khi Bottom Sheet bị ẩn
     */
    fun setOnHiddenCallback(callback: () -> Unit): BottomSheetBuilder {
        this.onBottomSheetHidden = callback
        return this
    }

    /**
     * Thiết lập callback khi Bottom Sheet được hiển thị
     */
    fun setOnShownCallback(callback: () -> Unit): BottomSheetBuilder {
        this.onBottomSheetShown = callback
        return this
    }

    /**
     * Thiết lập callback khi Bottom Sheet bị thu gọn
     */
    fun setOnCollapsedCallback(callback: () -> Unit): BottomSheetBuilder {
        this.onBottomSheetCollapsed = callback
        return this
    }

    /**
     * Thiết lập callback khi Bottom Sheet được mở rộng
     */
    fun setOnExpandedCallback(callback: (View, BottomSheetType?) -> Unit): BottomSheetBuilder {
        this.onBottomSheetExpanded = callback
        return this
    }

    /**
     * Thiết lập callback khi Bottom Sheet được kéo
     */
    fun setOnSlideCallback(callback: (View, Float, BottomSheetType?) -> Unit): BottomSheetBuilder {
        this.onBottomSheetSlide = callback
        return this
    }

    /**
     * Thiết lập xem Bottom Sheet có thể ẩn hoàn toàn hay không
     */
    fun setHideable(hideable: Boolean): BottomSheetBuilder {
        this.isHideable = hideable
        return this
    }

    /**
     * Thiết lập xem Bottom Sheet có fit với nội dung hay không
     */
    fun setFitToContents(fitToContents: Boolean): BottomSheetBuilder {
        this.isFitToContents = fitToContents
        return this
    }

    /**
     * Thiết lập trạng thái ban đầu của Bottom Sheet
     */
    fun setInitialState(state: Int): BottomSheetBuilder {
        this.initialState = state
        return this
    }

    /**
     * Thiết lập peek height cho Bottom Sheet
     */
    fun setPeekHeight(height: Int): BottomSheetBuilder {
        this.peekHeight = height
        return this
    }

    /**
     * Thiết lập xem có bỏ qua trạng thái collapsed hay không
     */
    fun setSkipCollapsed(skip: Boolean): BottomSheetBuilder {
        this.skipCollapsed = skip
        return this
    }

    fun setMaxHeight(height: Int): BottomSheetBuilder {
        this.maxHeight = height
        return this
    }

    fun setMaxHeightPercentage(percentage: Float, context: Context): BottomSheetBuilder {
        val screenHeight = context.resources.displayMetrics.heightPixels
        this.maxHeight = (screenHeight * percentage).toInt()
        return this
    }

    /**
     * Xây dựng và trả về BottomSheetController
     */
    fun build(): BottomSheetController {
        // Validate required parameters
        requireNotNull(fragmentManager) { "FragmentManager is required" }
        requireNotNull(bottomSheetContainer) { "BottomSheet container is required" }
        require(bottomSheetContentContainerId != 0) { "Content container ID is required" }
        requireNotNull(fragmentFactoryMap) { "Fragment factory map is required" }

        return BottomSheetController(
            fragmentManager = fragmentManager!!,
            bottomSheetContainer = bottomSheetContainer!!,
            bottomSheetContentContainerId = bottomSheetContentContainerId,
            fragmentFactoryMap = fragmentFactoryMap!!,
            onBottomSheetHidden = onBottomSheetHidden,
            onBottomSheetShown = onBottomSheetShown,
            onBottomSheetCollapsed = onBottomSheetCollapsed,
            onBottomSheetExpanded = onBottomSheetExpanded,
            onBottomSheetSlide = onBottomSheetSlide,
            isHideable = isHideable,
            isFitToContents = isFitToContents,
            initialState = initialState,
            peekHeight = peekHeight,
            skipCollapsed = skipCollapsed,
            maxHeight = maxHeight,
        )
    }
}

/**
 * Controller để quản lý Bottom Sheet được tạo từ BottomSheetBuilder
 */
class BottomSheetController internal constructor(
    private val fragmentManager: FragmentManager,
    private val bottomSheetContainer: LinearLayout,
    private val bottomSheetContentContainerId: Int,
    private val fragmentFactoryMap: Map<BottomSheetType, (Bundle?) -> BaseFragment<*>>,
    private val onBottomSheetHidden: (() -> Unit)?,
    private val onBottomSheetShown: (() -> Unit)?,
    private val onBottomSheetCollapsed: (() -> Unit)?,
    private val onBottomSheetExpanded: ((View, BottomSheetType?) -> Unit)?,
    private val onBottomSheetSlide: ((View, Float, BottomSheetType?) -> Unit)?,
    private val isHideable: Boolean,
    private val isFitToContents: Boolean,
    private val initialState: Int,
    private val peekHeight: Int,
    private val skipCollapsed: Boolean,
    private val maxHeight: Int = -1,
) {

    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    private var currentBottomSheetFragment: BaseFragment<*>? = null
    private var currentBottomSheetType: BottomSheetType? = null

    init {
        setupBottomSheet()
    }

    /**
     * Thiết lập BottomSheetBehavior và các callback
     */
    private fun setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetContainer)

        // Apply configuration
        bottomSheetBehavior.state = initialState
        bottomSheetBehavior.isHideable = isHideable
        bottomSheetBehavior.isFitToContents = isFitToContents
        bottomSheetBehavior.peekHeight = peekHeight
        bottomSheetBehavior.skipCollapsed = skipCollapsed
        if (maxHeight > 0) {
            bottomSheetBehavior.maxHeight = maxHeight
        }

        // Add callback để theo dõi các thay đổi trạng thái
        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_HIDDEN -> {
                        handleBottomSheetHidden()
                        onBottomSheetHidden?.invoke()
                        Logger.d(TAG, "Bottom sheet hidden")
                    }
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        onBottomSheetCollapsed?.invoke()
                        Logger.d(TAG, "Bottom sheet collapsed")
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        onBottomSheetExpanded?.invoke(bottomSheet, currentBottomSheetType)
                        Logger.d(TAG, "Bottom sheet expanded")
                    }
                    BottomSheetBehavior.STATE_DRAGGING -> {
                        Logger.d(TAG, "Bottom sheet dragging")
                    }
                    BottomSheetBehavior.STATE_SETTLING -> {
                        Logger.d(TAG, "Bottom sheet settling")
                    }
                    BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        Logger.d(TAG, "Bottom sheet half expanded")
                    }
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                onBottomSheetSlide?.invoke(bottomSheet, slideOffset, currentBottomSheetType)
            }
        })
    }

    /**
     * Xử lý khi Bottom Sheet bị ẩn
     */
    private fun handleBottomSheetHidden() {
        currentBottomSheetFragment?.let { fragment ->
            fragmentManager.beginTransaction()
                .remove(fragment)
                .commitAllowingStateLoss()
            Logger.d(TAG, "Removed bottom sheet fragment: ${fragment.javaClass.simpleName}")
        }
        currentBottomSheetFragment = null
        currentBottomSheetType = null
    }

    /**
     * Hiển thị Bottom Sheet với loại và dữ liệu được chỉ định
     */
    fun show(bottomSheetType: BottomSheetType, data: Bundle? = null) {
        // Remove current fragment if exists
        currentBottomSheetFragment?.let { fragment ->
            Logger.d(TAG, "Removed previous bottom sheet fragment: ${fragment.javaClass.simpleName}")
            fragmentManager.beginTransaction()
                .remove(fragment)
                .commitAllowingStateLoss()
            currentBottomSheetFragment = null
        }

        // Create new fragment using factory
        val fragmentCreator = fragmentFactoryMap[bottomSheetType]
        if (fragmentCreator == null) {
            Logger.e(TAG, "No fragment creator found for bottom sheet type: $bottomSheetType")
            return
        }

        val newFragment = fragmentCreator.invoke(data)
        currentBottomSheetFragment = newFragment
        currentBottomSheetType = bottomSheetType

        // Add new fragment to container
        fragmentManager.beginTransaction()
            .replace(bottomSheetContentContainerId, newFragment, bottomSheetType.name)
            .commitAllowingStateLoss()

        // Show bottom sheet
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        onBottomSheetShown?.invoke()

        Logger.d(TAG, "Showing bottom sheet of type: $bottomSheetType")
    }

    /**
     * Ẩn Bottom Sheet - fragment sẽ được destroy khi collapse hoàn toàn
     */
    fun hide() {
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        Logger.d(TAG, "Attempting to hide bottom sheet")
    }

    /**
     * Mở rộng Bottom Sheet hoàn toàn
     */
    fun expand() {
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        Logger.d(TAG, "Expanding bottom sheet")
    }

    /**
     * Thu gọn Bottom Sheet
     */
    fun collapse() {
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        Logger.d(TAG, "Collapsing bottom sheet")
    }

    /**
     * Kiểm tra xem Bottom Sheet có đang hiển thị hay không
     */
    fun isShowing(): Boolean {
        return bottomSheetBehavior.state != BottomSheetBehavior.STATE_HIDDEN
    }

    /**
     * Kiểm tra xem Bottom Sheet có đang được mở rộng hay không
     */
    fun isExpanded(): Boolean {
        return bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED
    }

    /**
     * Kiểm tra xem Bottom Sheet có đang bị thu gọn hay không
     */
    fun isCollapsed(): Boolean {
        return bottomSheetBehavior.state == BottomSheetBehavior.STATE_COLLAPSED
    }

    /**
     * Lấy trạng thái hiện tại của Bottom Sheet
     */
    fun getCurrentState(): Int {
        return bottomSheetBehavior.state
    }

    /**
     * Lấy fragment hiện tại trong Bottom Sheet
     */
    fun getCurrentFragment(): BaseFragment<*>? {
        return currentBottomSheetFragment
    }

    fun getCurrentBottomSheetType(): BottomSheetType? {
        return currentBottomSheetType
    }

    /**
     * Thiết lập peek height động
     */
    fun setPeekHeight(height: Int) {
        bottomSheetBehavior.peekHeight = height
    }

    /**
     * Thiết lập xem Bottom Sheet có thể ẩn hay không
     */
    fun setHideable(hideable: Boolean) {
        bottomSheetBehavior.isHideable = hideable
    }

    fun setMaxHeight(height: Int) {
        bottomSheetBehavior.maxHeight = height
        Logger.d(TAG, "Updated max height: $height")
    }

    fun getMaxHeight(): Int {
        return bottomSheetBehavior.maxHeight
    }

    fun setMaxHeightPercentage(percentage: Float, context: Context) {
        val screenHeight = context.resources.displayMetrics.heightPixels
        val newMaxHeight = (screenHeight * percentage).toInt()
        setMaxHeight(newMaxHeight)
    }
}