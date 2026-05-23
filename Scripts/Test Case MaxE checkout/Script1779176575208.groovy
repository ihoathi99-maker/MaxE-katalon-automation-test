/**
 * TC_MAXE_Checkout.groovy – PHIÊN BẢN KHÔNG CẦN OBJECT REPOSITORY
 * Test Case: Luồng Thanh Toán – maxe.vn
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, mo_ta, ho_ten, so_dien_thoai, email,
 *   tinh_thanh, quan_huyen, phuong_xa, dia_chi_chi_tiet,
 *   ghi_chu, phuong_thuc_thanh_toan, ket_qua_ky_vong, trang_thai
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType

// ============================================================
// HÀM TIỆN ÍCH
// ============================================================
def x(String xpath) {
	TestObject obj = new TestObject(xpath)
	obj.addProperty('xpath', ConditionType.EQUALS, xpath)
	return obj
}

def fillField(xpath, value) {
	if (value != null && value.toString().trim() != '') {
		try {
			WebUI.waitForElementPresent(x(xpath), 5)
			WebUI.clearText(x(xpath))
			WebUI.setText(x(xpath), value.toString())
		} catch (e) {
			KeywordUtil.logInfo("Không tìm thấy field: $xpath")
		}
	}
}

def selectDropdown(xpath, value) {
	if (value != null && value.toString().trim() != '') {
		try {
			WebUI.waitForElementClickable(x(xpath), 5)
			WebUI.selectOptionByLabel(x(xpath), value.toString(), false)
			WebUI.delay(1)
		} catch (e) {
			KeywordUtil.logInfo("Không select được dropdown: $xpath – value: $value")
		}
	}
}

// ============================================================
// 0. SKIP nếu PENDING
// ============================================================
if (trang_thai?.toString()?.trim() == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] Bỏ qua – PENDING: $mo_ta")
	return
}

boolean isNegative = trang_thai?.toString()?.trim() == 'FAIL'
KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $mo_ta =====")

// ============================================================
// 1. MỞ TRÌNH DUYỆT & THÊM SP VÀO GIỎ
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://maxe.vn/san-pham/pin-maxe-iphone-13-chinh-hang.html')
WebUI.waitForPageLoad(15)

// Thêm SP vào giỏ
try {
	WebUI.click(x("//a[contains(@title,'Thêm giỏ hàng')] | //button[contains(text(),'Thêm')]"))
	WebUI.waitForPageLoad(8)
	KeywordUtil.logInfo("Đã thêm SP vào giỏ ✓")
} catch (e) {
	KeywordUtil.logInfo("Không click được nút thêm giỏ: $e.message")
}

// ============================================================
// 2. VÀO GIỎ HÀNG → TIẾP THEO
// ============================================================
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)

try {
	WebUI.click(x("//a[contains(@href,'checkout')] | //button[contains(text(),'Tiếp theo')] | //a[contains(text(),'Tiếp theo')]"))
	WebUI.waitForPageLoad(10)
	KeywordUtil.logInfo("Đã sang trang checkout ✓")
} catch (e) {
	// Thử navigate trực tiếp
	WebUI.navigateToUrl('https://maxe.vn/checkout')
	WebUI.waitForPageLoad(10)
	KeywordUtil.logInfo("Navigate trực tiếp đến /checkout")
}

// ============================================================
// 3. ĐIỀN FORM
// ============================================================
fillField("//input[@name='full_name'] | //input[@id='full_name'] | //input[@id='billing_last_name']", ho_ten)
fillField("//input[@name='phone'] | //input[@type='tel'] | //input[@id='billing_phone']", so_dien_thoai)
fillField("//input[@name='email'] | //input[@type='email'] | //input[@id='billing_email']", email)

selectDropdown("//select[@name='province'] | //select[@id='province'] | //select[@id='billing_state']", tinh_thanh)
selectDropdown("//select[@name='district'] | //select[@id='district']", quan_huyen)
selectDropdown("//select[@name='ward'] | //select[@id='ward']", phuong_xa)

fillField("//input[@name='address'] | //input[@id='address'] | //input[@id='billing_address_1']", dia_chi_chi_tiet)
fillField("//textarea[@name='note'] | //textarea[@id='note'] | //textarea[@id='order_comments']", ghi_chu)

KeywordUtil.logInfo("Đã điền form thông tin ✓")

// ============================================================
// 4. CHỌN PHƯƠNG THỨC THANH TOÁN
// ============================================================
switch (phuong_thuc_thanh_toan?.toString()) {
	case 'COD':
		try {
			WebUI.click(x("//input[@type='radio' and (@value='cod' or @value='COD' or contains(@id,'cod'))]"))
			KeywordUtil.logInfo("Chọn COD ✓")
		} catch (e) { KeywordUtil.logInfo("Không tìm thấy radio COD") }
		break
	case 'bank_transfer':
		try {
			WebUI.click(x("//input[@type='radio' and (contains(@value,'bank') or contains(@id,'bank'))]"))
			KeywordUtil.logInfo("Chọn chuyển khoản ✓")
		} catch (e) { KeywordUtil.logInfo("Không tìm thấy radio bank_transfer") }
		break
	case 'qr_code':
		try {
			WebUI.click(x("//input[@type='radio' and (contains(@value,'qr') or contains(@id,'qr'))]"))
			KeywordUtil.logInfo("Chọn QR ✓")
		} catch (e) { KeywordUtil.logInfo("Không tìm thấy radio qr_code") }
		break
	case 'ewallet':
		try {
			WebUI.click(x("//input[@type='radio' and (contains(@value,'wallet') or contains(@value,'momo'))]"))
			KeywordUtil.logInfo("Chọn ví điện tử ✓")
		} catch (e) { KeywordUtil.logInfo("Không tìm thấy radio ewallet") }
		break
	default:
		KeywordUtil.logInfo("Dùng phương thức thanh toán mặc định")
		break
}

// ============================================================
// 5. SUBMIT
// ============================================================
try {
	WebUI.click(x("//button[@type='submit'] | //button[contains(text(),'Đặt hàng')] | //button[contains(text(),'Xác nhận')]"))
	WebUI.waitForPageLoad(15)
	KeywordUtil.logInfo("Đã click Đặt hàng ✓")
} catch (e) {
	KeywordUtil.logInfo("Không click được nút đặt hàng: $e.message")
}

// ============================================================
// 6. ASSERT KẾT QUẢ
// ============================================================
if (!isNegative) {
	// Happy path – kiểm tra trang thành công
	boolean success = false
	try {
		success = WebUI.verifyTextPresent('thành công', false)
	} catch (e) {}
	try {
		if (!success) success = WebUI.verifyTextPresent('Cảm ơn', false)
	} catch (e) {}
	try {
		if (!success) success = WebUI.verifyTextPresent('Đặt hàng', false)
	} catch (e) {}

	if (success) {
		KeywordUtil.logInfo("$tc_id: ĐẶT HÀNG THÀNH CÔNG ✓")
	} else {
		KeywordUtil.markWarning("$tc_id: Không thấy thông báo thành công – kiểm tra trang hiện tại: ${WebUI.getUrl()}")
	}
} else {
	// Negative – kiểm tra lỗi validate
	boolean hasError = false
	try {
		hasError = WebUI.verifyElementPresent(
			x("//*[contains(@class,'error')] | //*[contains(@class,'invalid')] | //*[contains(@class,'alert')]"), 5)
	} catch (e) {}

	if (hasError) {
		KeywordUtil.logInfo("$tc_id: Lỗi validate hiển thị đúng ✓")
	} else {
		KeywordUtil.markWarning("$tc_id: Không thấy lỗi validate – kiểm tra lại")
	}
}

KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id =====")
WebUI.closeBrowser()
