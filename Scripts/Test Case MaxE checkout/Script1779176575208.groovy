/**
 * TC_MAXE_Checkout.groovy
 * Test Case: Luồng Thanh Toán – maxe.vn
 * Dùng với Data File: MAXE_Checkout (sheet "Checkout")
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, mo_ta, ho_ten, so_dien_thoai, email,
 *   tinh_thanh, quan_huyen, phuong_xa, dia_chi_chi_tiet,
 *   ghi_chu, phuong_thuc_thanh_toan, ket_qua_ky_vong, trang_thai
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil
import org.openqa.selenium.Keys

// ============================================================
// 0. SKIP nếu TC đang PENDING
// ============================================================
if (trang_thai == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] Bỏ qua – trạng thái PENDING: $mo_ta")
	return
}

KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $mo_ta =====")

// Phân loại TC
boolean isNegative = trang_thai == 'FAIL'

// ============================================================
// 1. MỞ TRÌNH DUYỆT & THÊM SẢN PHẨM VÀO GIỎ HÀNG
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()

// Thêm sản phẩm mặc định vào giỏ để có thể checkout
WebUI.navigateToUrl('https://maxe.vn/san-pham/pin-maxe-iphone-13-chinh-hang.html')
WebUI.waitForPageLoad(10)
WebUI.click(findTestObject('Page_Product/btn_them_gio_hang'))
WebUI.waitForElementPresent(findTestObject('Page_Cart/msg_added_to_cart'), 5)
KeywordUtil.logInfo("Đã thêm sản phẩm mặc định vào giỏ hàng")

// ============================================================
// 2. VÀO TRANG GIỎ HÀNG → TIẾP THEO
// ============================================================
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)

WebUI.verifyElementNotPresent(
	findTestObject('Page_Cart/msg_gio_trong'), 5)

WebUI.click(findTestObject('Page_Cart/btn_tiep_theo'))
WebUI.waitForPageLoad(10)

// Verify đã sang trang checkout
WebUI.verifyMatch(WebUI.getUrl(), '.*checkout.*', true)
KeywordUtil.logInfo("Đã vào trang Thông tin đặt hàng ✓")

// ============================================================
// 3. ĐIỀN FORM THÔNG TIN GIAO HÀNG
// ============================================================

// --- Họ và tên ---
WebUI.waitForElementPresent(findTestObject('Page_Checkout/input_ho_ten'), 10)
WebUI.clearText(findTestObject('Page_Checkout/input_ho_ten'))
if (ho_ten != null && ho_ten != '') {
	WebUI.setText(findTestObject('Page_Checkout/input_ho_ten'), ho_ten)
}

// --- Số điện thoại ---
WebUI.clearText(findTestObject('Page_Checkout/input_so_dien_thoai'))
if (so_dien_thoai != null && so_dien_thoai != '') {
	WebUI.setText(findTestObject('Page_Checkout/input_so_dien_thoai'), so_dien_thoai)
}

// --- Email ---
WebUI.clearText(findTestObject('Page_Checkout/input_email'))
if (email != null && email != '') {
	WebUI.setText(findTestObject('Page_Checkout/input_email'), email)
}

// --- Tỉnh/Thành phố ---
if (tinh_thanh != null && tinh_thanh != '') {
	WebUI.selectOptionByLabel(
		findTestObject('Page_Checkout/dropdown_tinh_thanh'), tinh_thanh, false)
	WebUI.delay(1) // Chờ Quận/Huyện load
}

// --- Quận/Huyện ---
if (quan_huyen != null && quan_huyen != '') {
	WebUI.waitForElementClickable(
		findTestObject('Page_Checkout/dropdown_quan_huyen'), 5)
	WebUI.selectOptionByLabel(
		findTestObject('Page_Checkout/dropdown_quan_huyen'), quan_huyen, false)
	WebUI.delay(1) // Chờ Phường/Xã load
}

// --- Phường/Xã ---
if (phuong_xa != null && phuong_xa != '') {
	WebUI.waitForElementClickable(
		findTestObject('Page_Checkout/dropdown_phuong_xa'), 5)
	WebUI.selectOptionByLabel(
		findTestObject('Page_Checkout/dropdown_phuong_xa'), phuong_xa, false)
	WebUI.delay(1)
}

// --- Địa chỉ chi tiết ---
WebUI.clearText(findTestObject('Page_Checkout/input_dia_chi'))
if (dia_chi_chi_tiet != null && dia_chi_chi_tiet != '') {
	WebUI.setText(findTestObject('Page_Checkout/input_dia_chi'), dia_chi_chi_tiet)
}

// --- Ghi chú (không bắt buộc) ---
if (ghi_chu != null && ghi_chu != '') {
	WebUI.clearText(findTestObject('Page_Checkout/textarea_ghi_chu'))
	WebUI.setText(findTestObject('Page_Checkout/textarea_ghi_chu'), ghi_chu)
}

KeywordUtil.logInfo("Đã điền xong thông tin giao hàng")

// ============================================================
// 4. CHỌN PHƯƠNG THỨC THANH TOÁN
// ============================================================
switch (phuong_thuc_thanh_toan) {
	case 'COD':
		WebUI.click(findTestObject('Page_Checkout/radio_cod'))
		KeywordUtil.logInfo("Chọn thanh toán: COD")
		break

	case 'bank_transfer':
		WebUI.click(findTestObject('Page_Checkout/radio_bank_transfer'))
		KeywordUtil.logInfo("Chọn thanh toán: Chuyển khoản ngân hàng")
		break

	case 'qr_code':
		WebUI.click(findTestObject('Page_Checkout/radio_qr_code'))
		KeywordUtil.logInfo("Chọn thanh toán: QR Code")
		break

	case 'ewallet':
		WebUI.click(findTestObject('Page_Checkout/radio_ewallet'))
		KeywordUtil.logInfo("Chọn thanh toán: Ví điện tử")
		break

	default:
		// Mặc định COD
		WebUI.click(findTestObject('Page_Checkout/radio_cod'))
		KeywordUtil.logInfo("Mặc định COD")
		break
}

// ============================================================
// 5. SUBMIT ĐƠN HÀNG
// ============================================================
WebUI.click(findTestObject('Page_Checkout/btn_dat_hang'))
WebUI.waitForPageLoad(10)

// ============================================================
// 6. ASSERT KẾT QUẢ
// ============================================================

if (!isNegative) {
	// ---- HAPPY PATH: Đặt hàng thành công ----
	boolean successPage = WebUI.verifyTextPresent('Đặt hàng thành công', false)

	if (!successPage) {
		// Thử kiểm tra thêm các text khác tuỳ site
		successPage = WebUI.verifyTextPresent('Cảm ơn', false) ||
					  WebUI.verifyTextPresent('thanh cong', false)
	}

	assert successPage : "[$tc_id] FAILED – Không thấy trang xác nhận đặt hàng thành công"

	// Verify URL chuyển sang trang success
	WebUI.verifyMatch(WebUI.getUrl(), '.*(success|complete|thank|order).*', true)

	// Verify có mã đơn hàng
	boolean hasOrderId = WebUI.verifyElementPresent(
		findTestObject('Page_Checkout/txt_ma_don_hang'), 5)
	if (hasOrderId) {
		String orderId = WebUI.getText(findTestObject('Page_Checkout/txt_ma_don_hang'))
		KeywordUtil.logInfo("$tc_id: Mã đơn hàng = $orderId ✓")
	}

	// Kiểm tra ghi chú được lưu (TC_CHK_10)
	if (tc_id == 'TC_CHK_10' && ghi_chu != '') {
		boolean notePresent = WebUI.verifyTextPresent(ghi_chu, false)
		KeywordUtil.logInfo("TC_CHK_10: Ghi chú lưu đúng = $notePresent")
	}

	KeywordUtil.logInfo("$tc_id: ĐẶT HÀNG THÀNH CÔNG ✓")

} else {
	// ---- NEGATIVE TEST: Kiểm tra thông báo lỗi validate ----
	boolean hasError = WebUI.verifyElementPresent(
		findTestObject('Page_Checkout/msg_loi_validate'), 5)

	assert hasError : "[$tc_id] FAILED – Không hiển thị lỗi validate như kỳ vọng"

	// Kiểm tra từng loại lỗi theo TC
	switch (tc_id) {
		case 'TC_CHK_06':
			WebUI.verifyTextPresent('họ tên', false) ||
			WebUI.verifyTextPresent('ho ten', false) ||
			WebUI.verifyTextPresent('required', false)
			KeywordUtil.logInfo("TC_CHK_06: Báo lỗi thiếu họ tên ✓")
			break

		case 'TC_CHK_07':
			WebUI.verifyTextPresent('điện thoại', false) ||
			WebUI.verifyTextPresent('phone', false)
			KeywordUtil.logInfo("TC_CHK_07: Báo lỗi SĐT không hợp lệ ✓")
			break

		case 'TC_CHK_08':
			WebUI.verifyTextPresent('email', false)
			KeywordUtil.logInfo("TC_CHK_08: Báo lỗi Email không hợp lệ ✓")
			break

		case 'TC_CHK_09':
			WebUI.verifyTextPresent('địa chỉ', false) ||
			WebUI.verifyTextPresent('address', false)
			KeywordUtil.logInfo("TC_CHK_09: Báo lỗi thiếu địa chỉ ✓")
			break

		default:
			KeywordUtil.logInfo("$tc_id: Có lỗi validate hiển thị ✓")
			break
	}

	// Verify vẫn ở trang checkout (chưa submit được)
	WebUI.verifyMatch(WebUI.getUrl(), '.*checkout.*', true)
	KeywordUtil.logInfo("$tc_id: Validate PASSED – Không cho submit khi thiếu/sai dữ liệu ✓")
}

// ============================================================
// 7. ĐÓNG TRÌNH DUYỆT
// ============================================================
KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id – ${isNegative ? 'NEGATIVE OK' : 'PASSED'} =====")
WebUI.closeBrowser()
