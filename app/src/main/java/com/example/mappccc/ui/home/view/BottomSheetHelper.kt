package com.example.mappccc.ui.home.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.FragmentManager
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.home.model.BottomSheetType
import com.example.mappccc.ui.home.view.DetailLocationBottomSheetFragment
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior

/**
 * Lớp trợ giúp quản lý Bottom Sheet cho MainFragment.
 * Tách biệt logic Bottom Sheet khỏi MainFragment để tuân thủ nguyên tắc Clean Code.
 *
 * @param fragmentManager FragmentManager để thực hiện các giao dịch fragment.
 * @param bottomSheetContainer LinearLayout là container của Bottom Sheet.
 * @param bottomSheetContentContainerId ID của FragmentContainerView nơi các fragment Bottom Sheet sẽ được hiển thị.
 * @param onBottomSheetHidden Một lambda được gọi khi Bottom Sheet bị ẩn.
 */
class BottomSheetHelper(
    private val fragmentManager: FragmentManager,
    private val bottomSheetContainer: LinearLayout,
    private val bottomSheetContentContainerId: Int,
    private val fragmentFactoryMap: Map<BottomSheetType, (Bundle?) -> BaseFragment<*>>,
    private val onBottomSheetHidden: () -> Unit,
) {

    // Behavior của Bottom Sheet để kiểm soát trạng thái của nó (thu gọn, mở rộng, ẩn).
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    // Fragment Bottom Sheet hiện tại đang được hiển thị.
    private var currentBottomSheetFragment: BaseFragment<*>? = null

    init {
        // Khởi tạo Bottom Sheet khi lớp này được tạo.
        setupBottomSheet()
    }

    /**
     * Thiết lập BottomSheetBehavior và thêm callback để xử lý các thay đổi trạng thái.
     * Khi Bottom Sheet bị ẩn (STATE_HIDDEN), fragment hiện tại sẽ được loại bỏ
     * và callback onBottomSheetHidden sẽ được gọi.
     */
    private fun setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetContainer)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN // Bắt đầu ở trạng thái ẩn
        bottomSheetBehavior.isHideable = true // Cho phép Bottom Sheet ẩn hoàn toàn

        // Thêm callback để theo dõi các thay đổi trạng thái của Bottom Sheet.
        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                // Xử lý khi trạng thái Bottom Sheet thay đổi.
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    // Nếu Bottom Sheet bị ẩn, loại bỏ fragment hiện tại khỏi container.
                    currentBottomSheetFragment?.let {
                        fragmentManager.beginTransaction().remove(it).commitAllowingStateLoss()
                    }
                    currentBottomSheetFragment = null // Đặt lại tham chiếu fragment
                    onBottomSheetHidden.invoke() // Gọi callback báo Bottom Sheet đã ẩn
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // Xử lý các sự kiện trượt của Bottom Sheet (nếu cần).
                Log.d(TAG, "onSlide: $slideOffset")
            }
        })
    }

    /**
     * Hiển thị Bottom Sheet với loại và dữ liệu đã cho.
     * Nếu có một Bottom Sheet khác đang hiển thị, nó sẽ bị loại bỏ trước khi hiển thị cái mới.
     *
     * @param bottomSheetType Loại Bottom Sheet cần hiển thị.
     * @param data Bundle chứa dữ liệu cần truyền cho fragment Bottom Sheet (mặc định là null).
     */
    fun showBottomSheet(bottomSheetType: BottomSheetType, data: Bundle? = null) {
        // Loại bỏ fragment Bottom Sheet hiện tại nếu có để tránh chồng chéo.
        currentBottomSheetFragment?.let {
            fragmentManager.beginTransaction().remove(it).commitAllowingStateLoss()
            currentBottomSheetFragment = null
            Logger.d(TAG, "Removed previous bottom sheet fragment.")
        }

        // Sử dụng fragmentFactoryMap để tạo fragment, loại bỏ coupling trực tiếp.
        val fragmentCreator = fragmentFactoryMap[bottomSheetType]
        if (fragmentCreator == null) {
            Logger.e(TAG, "No fragment creator found for bottom sheet type: $bottomSheetType")
            return
        }

        val newFragment = fragmentCreator.invoke(data)

        currentBottomSheetFragment = newFragment // Lưu tham chiếu đến fragment mới
        // Thay thế nội dung của container Bottom Sheet bằng fragment mới.
        fragmentManager.beginTransaction()
            .replace(bottomSheetContentContainerId, newFragment, bottomSheetType.name)
            .commitAllowingStateLoss() // Sử dụng commitAllowingStateLoss cho các giao dịch có thể xảy ra sau onSaveInstanceState

        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED // Hiển thị Bottom Sheet (thu gọn)
        Logger.d(TAG, "Showing bottom sheet of type: $bottomSheetType")
    }

    /**
     * Ẩn Bottom Sheet bằng cách thay đổi trạng thái của nó thành STATE_HIDDEN.
     */
    fun hideBottomSheet() {
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        Logger.d(TAG, "Attempting to hide bottom sheet.")
    }

    /**
     * Kiểm tra xem Bottom Sheet có đang hiển thị hay không (không ở trạng thái HIDDEN).
     *
     * @return True nếu Bottom Sheet đang hiển thị, ngược lại là False.
     */
    fun isBottomSheetShowing(): Boolean {
        return bottomSheetBehavior.state != BottomSheetBehavior.STATE_HIDDEN
    }
}
