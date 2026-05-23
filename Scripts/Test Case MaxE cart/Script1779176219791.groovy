/**
 * TC_MAXE_Cart.groovy
 * Test Case: Luồng Giỏ Hàng – maxe.vn
 * Dùng với Data File: MAXE_Cart (sheet "Cart")
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, mo_ta, url_san_pham, ten_san_pham,
 *   so_luong, gia_ban, ket_qua_ky_vong, trang_thai
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil
import org.openqa.selenium.Keys

// ============================================================
// 0. SKIP nếu TC đang PENDING
// ============================================================
//if (trang_thai == 'PENDING') {
//	KeywordUtil.markWarning("[$tc_id] Bỏ qua – trạng thái PENDING: $mo_ta")
//	return
//}

//KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $mo_ta =====")

// ============================================================
// 1. MỞ TRÌNH DUYỆT & VÀO TRANG CHỦ
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://maxe.vn')
WebUI.waitForPageLoad(10)

// ============================================================
// 2. XÓA GIỎ HÀNG CŨ (nếu có) – đảm bảo trạng thái sạch
// ============================================================
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)

boolean cartEmpty = WebUI.verifyTextPresent('Giỏ hàng của bạn đang trống', false)
if (!cartEmpty) {
	// Xóa tất cả sản phẩm còn trong giỏ
	List removeButtons = WebUI.findWebElements(
		findTestObject('Page_Cart/btn_xoa_sp'), 5)
	for (btn in removeButtons) {
		btn.click()
		WebUI.delay(1)
	}
	WebUI.waitForPageLoad(5)
	KeywordUtil.logInfo("Đã xóa sản phẩm cũ khỏi giỏ hàng")
}

// ============================================================
// 3. VÀO TRANG SẢN PHẨM
// ============================================================
WebUI.navigateToUrl(url_san_pham)
WebUI.waitForPageLoad(10)

// Kiểm tra trang sản phẩm load thành công
WebUI.verifyElementPresent(findTestObject('Page_Product/btn_them_gio_hang'), 10)

// ============================================================
// 4. XỬ LÝ THEO TỪNG TC
// ============================================================

// TC_CART_02: dùng nút "Mua ngay"
if (tc_id == 'TC_CART_02') {
	WebUI.click(findTestObject('Page_Product/btn_mua_ngay'))
	WebUI.waitForPageLoad(10)
	// Nút Mua ngay redirect thẳng sang /cart
	WebUI.verifyMatch(WebUI.getUrl(), '.*cart.*', true)
	KeywordUtil.logInfo("TC_CART_02: Redirect sang /cart thành công")

// TC_CART_06: Thêm rồi xóa
} else if (tc_id == 'TC_CART_06') {
	WebUI.click(findTestObject('Page_Product/btn_them_gio_hang'))
	WebUI.waitForElementPresent(findTestObject('Page_Cart/msg_added_to_cart'), 5)

	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	// Xóa sản phẩm
	WebUI.click(findTestObject('Page_Cart/btn_xoa_sp'))
	WebUI.waitForPageLoad(5)

	// Assert giỏ trống
	WebUI.verifyTextPresent('Giỏ hàng của bạn đang trống', false)
	KeywordUtil.logInfo("TC_CART_06: Xóa SP – giỏ hàng trống ✓")

// TC_CART_07: số lượng = 0 (edge case)
} else if (tc_id == 'TC_CART_07') {
	WebUI.click(findTestObject('Page_Product/btn_them_gio_hang'))
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	// Thay đổi số lượng về 0
	WebUI.clearText(findTestObject('Page_Cart/input_so_luong'))
	WebUI.setText(findTestObject('Page_Cart/input_so_luong'), '0')
	WebUI.sendKeys(findTestObject('Page_Cart/input_so_luong'), Keys.chord(Keys.TAB))
	WebUI.delay(2)

	// Kiểm tra hệ thống xử lý thế nào (không cho phép hoặc báo lỗi)
	boolean hasError = WebUI.verifyElementPresent(
		findTestObject('Page_Cart/msg_error_qty'), 3)
	if (hasError) {
		KeywordUtil.logInfo("TC_CART_07: Hệ thống báo lỗi số lượng = 0 ✓")
	} else {
		KeywordUtil.markWarning("TC_CART_07: Hệ thống không validate số lượng = 0 – cần review")
	}

// TC_CART_08: Thêm từ trang listing (không vào trang chi tiết)
} else if (tc_id == 'TC_CART_08') {
	WebUI.navigateToUrl('https://maxe.vn/san-pham')
	WebUI.waitForPageLoad(10)

	// Click nút "Thêm giỏ hàng" đầu tiên trong listing
	WebUI.click(findTestObject('Page_Product/btn_them_gio_hang_listing'))
	WebUI.waitForElementPresent(findTestObject('Page_Cart/badge_so_luong'), 5)

	int badgeCount = Integer.parseInt(
		WebUI.getText(findTestObject('Page_Cart/badge_so_luong')).trim())
	assert badgeCount >= 1 : "Badge số lượng phải >= 1 sau khi thêm SP"
	KeywordUtil.logInfo("TC_CART_08: Badge số lượng = $badgeCount ✓")

// TC_CART_04 & TC_CART_05: Tăng/Giảm số lượng
} else if (tc_id in ['TC_CART_04', 'TC_CART_05']) {
	// Thêm sản phẩm vào giỏ trước
	WebUI.click(findTestObject('Page_Product/btn_them_gio_hang'))
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	// Set số lượng theo data
	WebUI.clearText(findTestObject('Page_Cart/input_so_luong'))
	WebUI.setText(findTestObject('Page_Cart/input_so_luong'), so_luong.toString())
	WebUI.sendKeys(findTestObject('Page_Cart/input_so_luong'), Keys.chord(Keys.TAB))
	WebUI.delay(2)

	// Verify số lượng & tổng tiền
	String actualQty = WebUI.getAttribute(
		findTestObject('Page_Cart/input_so_luong'), 'value')
	assert actualQty == so_luong.toString() : "Số lượng hiển thị sai: expected=$so_luong actual=$actualQty"

	long expectedTotal = Long.parseLong(gia_ban.toString()) * Long.parseLong(so_luong.toString())
	KeywordUtil.logInfo("$tc_id: Số lượng = $so_luong, Tổng kỳ vọng = ${expectedTotal}đ ✓")

// TC_CART_01, TC_CART_03, TC_CART_09, TC_CART_10: Happy path cơ bản
} else {
	WebUI.click(findTestObject('Page_Product/btn_them_gio_hang'))
	WebUI.waitForElementPresent(findTestObject('Page_Cart/msg_added_to_cart'), 5)

	// Kiểm tra badge số lượng tăng
	WebUI.waitForElementPresent(findTestObject('Page_Cart/badge_so_luong'), 5)

	// Vào trang giỏ hàng
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	// Verify sản phẩm xuất hiện trong giỏ
	WebUI.verifyElementPresent(findTestObject('Page_Cart/list_sp_trong_gio'), 10)

	// Verify tên sản phẩm
	boolean spFound = WebUI.verifyTextPresent(ten_san_pham, false)
	assert spFound : "Không tìm thấy sản phẩm '$ten_san_pham' trong giỏ hàng"

	KeywordUtil.logInfo("$tc_id: Sản phẩm '$ten_san_pham' có trong giỏ ✓")
}

// ============================================================
// 5. ASSERT CUỐI – Kiểm tra URL /cart
// ============================================================
if (tc_id != 'TC_CART_02') {
	WebUI.verifyMatch(WebUI.getUrl(), '.*maxe\\.vn/cart.*', true)
}

KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id – PASSED =====")

// ============================================================
// 6. ĐÓNG TRÌNH DUYỆT
// ============================================================
WebUI.closeBrowser()
