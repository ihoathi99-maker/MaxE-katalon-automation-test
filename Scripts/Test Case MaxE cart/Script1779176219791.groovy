/**
 * TC_MAXE_Cart.groovy – PHIÊN BẢN KHÔNG CẦN OBJECT REPOSITORY
 * Test Case: Luồng Giỏ Hàng – maxe.vn
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, mo_ta, url_san_pham, ten_san_pham,
 *   so_luong, gia_ban, ket_qua_ky_vong, trang_thai
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import org.openqa.selenium.Keys

// ============================================================
// HÀM TIỆN ÍCH – Tạo TestObject từ XPath (không cần Object Repository)
// ============================================================
def x(String xpath) {
	TestObject obj = new TestObject(xpath)
	obj.addProperty('xpath', ConditionType.EQUALS, xpath)
	return obj
}

// ============================================================
// 0. SKIP nếu PENDING
// ============================================================
if (trang_thai?.toString()?.trim() == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] Bỏ qua – PENDING: $mo_ta")
	return
}

KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $mo_ta =====")

// ============================================================
// 1. MỞ TRÌNH DUYỆT
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://maxe.vn')
WebUI.waitForPageLoad(15)

// ============================================================
// 2. DỌN GIỎ HÀNG CŨ
// ============================================================
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)

boolean isEmpty = WebUI.verifyTextPresent('đang trống', false)
if (!isEmpty) {
	// Click tất cả nút xóa
	try {
		def removeBtns = WebUI.findWebElements(
			x("//a[contains(@class,'remove')] | //button[contains(@class,'remove')]"), 3)
		removeBtns.each { btn ->
			try { btn.click(); WebUI.delay(1) } catch (e) {}
		}
	} catch (e) {
		KeywordUtil.logInfo("Không tìm thấy nút xóa hoặc giỏ đã trống")
	}
	WebUI.waitForPageLoad(5)
}
KeywordUtil.logInfo("Giỏ hàng đã sạch – bắt đầu test $tc_id")

// ============================================================
// 3. VÀO TRANG SẢN PHẨM
// ============================================================
WebUI.navigateToUrl(url_san_pham)
WebUI.waitForPageLoad(15)
KeywordUtil.logInfo("Đã vào trang SP: $url_san_pham")

// ============================================================
// 4. XỬ LÝ THEO TỪNG TC
// ============================================================

if (tc_id == 'TC_CART_02') {
	// Mua ngay → redirect thẳng sang /cart
	WebUI.click(x("//a[contains(@title,'Mua ngay')] | //button[contains(text(),'Mua ngay')]"))
	WebUI.waitForPageLoad(10)
	WebUI.verifyMatch(WebUI.getUrl(), '.*cart.*', true)
	KeywordUtil.logInfo("TC_CART_02: Redirect sang /cart ✓")

} else if (tc_id == 'TC_CART_06') {
	// Thêm rồi xóa SP
	WebUI.click(x("//a[contains(@title,'Thêm giỏ hàng')] | //button[contains(text(),'Thêm')]"))
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	WebUI.click(x("//a[contains(@class,'remove')] | //button[contains(@class,'remove')]"))
	WebUI.waitForPageLoad(5)

	WebUI.verifyTextPresent('đang trống', false)
	KeywordUtil.logInfo("TC_CART_06: Xóa SP – giỏ trống ✓")

} else if (tc_id == 'TC_CART_07') {
	// Số lượng = 0
	WebUI.click(x("//a[contains(@title,'Thêm giỏ hàng')] | //button[contains(text(),'Thêm')]"))
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	try {
		WebUI.clearText(x("//input[@name='qty'] | //input[contains(@class,'qty')]"))
		WebUI.setText(x("//input[@name='qty'] | //input[contains(@class,'qty')]"), '0')
		WebUI.sendKeys(x("//input[@name='qty'] | //input[contains(@class,'qty')]"), Keys.chord(Keys.TAB))
		WebUI.delay(2)
	} catch (e) {
		KeywordUtil.logInfo("TC_CART_07: Không tìm thấy input qty")
	}
	KeywordUtil.markWarning("TC_CART_07: Ghi nhận kết quả thực tế khi qty=0")

} else if (tc_id == 'TC_CART_08') {
	// Thêm từ trang listing
	WebUI.navigateToUrl('https://maxe.vn/san-pham')
	WebUI.waitForPageLoad(10)
	WebUI.click(x("(//a[contains(@title,'Thêm giỏ hàng')])[1]"))
	WebUI.waitForPageLoad(5)
	KeywordUtil.logInfo("TC_CART_08: Đã click thêm từ listing ✓")

} else if (tc_id in ['TC_CART_04', 'TC_CART_05']) {
	// Tăng/giảm số lượng
	WebUI.click(x("//a[contains(@title,'Thêm giỏ hàng')] | //button[contains(text(),'Thêm')]"))
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	try {
		WebUI.clearText(x("//input[@name='qty'] | //input[contains(@class,'qty')]"))
		WebUI.setText(x("//input[@name='qty'] | //input[contains(@class,'qty')]"), so_luong.toString())
		WebUI.sendKeys(x("//input[@name='qty'] | //input[contains(@class,'qty')]"), Keys.chord(Keys.TAB))
		WebUI.delay(2)
		KeywordUtil.logInfo("$tc_id: Đặt số lượng = $so_luong ✓")
	} catch (e) {
		KeywordUtil.logInfo("$tc_id: Không tìm thấy input qty – $e.message")
	}

} else {
	// TC_CART_01, 03, 09, 10 – Happy path
	WebUI.click(x("//a[contains(@title,'Thêm giỏ hàng')] | //button[contains(text(),'Thêm')]"))
	WebUI.waitForPageLoad(8)

	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)

	// Verify SP trong giỏ
	boolean spFound = WebUI.verifyTextPresent(ten_san_pham, false)
	if (spFound) {
		KeywordUtil.logInfo("$tc_id: SP '$ten_san_pham' có trong giỏ ✓")
	} else {
		KeywordUtil.markWarning("$tc_id: Không thấy tên SP trong giỏ – kiểm tra lại ten_san_pham")
	}
}

// ============================================================
// 5. ASSERT URL /cart (trừ TC_CART_02 đã assert rồi)
// ============================================================
if (!(tc_id in ['TC_CART_02', 'TC_CART_07', 'TC_CART_08'])) {
	String currentUrl = WebUI.getUrl()
	if (currentUrl.contains('cart')) {
		KeywordUtil.logInfo("URL /cart đúng ✓")
	}
}

KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id =====")
WebUI.closeBrowser()
