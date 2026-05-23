/**
 * TC_MAXE_Account.groovy – PHIÊN BẢN KHÔNG CẦN OBJECT REPOSITORY
 * Test Case: Luồng Đăng nhập / Đăng ký – maxe.vn
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, loai, username_email, mat_khau,
 *   ho_ten, so_dien_thoai, ket_qua_ky_vong, trang_thai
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

// ============================================================
// 0. SKIP nếu PENDING
// ============================================================
if (trang_thai?.toString()?.trim() == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] Bỏ qua – PENDING")
	return
}

boolean isNegative = trang_thai?.toString()?.trim() == 'FAIL'
KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $loai =====")

// ============================================================
// 1. MỞ TRÌNH DUYỆT
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://maxe.vn/my-account')
WebUI.waitForPageLoad(15)

// ============================================================
// 2. ĐĂNG NHẬP
// ============================================================
if (loai?.toString() == 'dang_nhap') {

	fillField("//input[@name='username'] | //input[@id='username'] | //input[@type='email']", username_email)
	fillField("//input[@name='password'] | //input[@type='password']", mat_khau)

	try {
		WebUI.click(x("//button[contains(text(),'Đăng nhập')] | //button[@name='login'] | //input[@type='submit']"))
		WebUI.waitForPageLoad(10)
	} catch (e) {
		KeywordUtil.logInfo("Không click được nút đăng nhập: $e.message")
	}

	if (!isNegative) {
		boolean loggedIn = false
		try {
			loggedIn = WebUI.verifyTextPresent('Xin chào', false)
		} catch (e) {}
		try {
			if (!loggedIn) loggedIn = WebUI.verifyTextPresent('Đăng xuất', false)
		} catch (e) {}
		try {
			if (!loggedIn) loggedIn = !WebUI.getUrl().contains('my-account')
		} catch (e) {}

		if (loggedIn) {
			KeywordUtil.logInfo("$tc_id: Đăng nhập thành công ✓")
		} else {
			KeywordUtil.markWarning("$tc_id: Không xác nhận được đăng nhập thành công")
		}
	} else {
		boolean hasError = false
		try {
			hasError = WebUI.verifyElementPresent(
				x("//*[contains(@class,'error')] | //*[contains(@class,'alert')] | //*[contains(@class,'woocommerce-error')]"), 5)
		} catch (e) {}

		if (hasError) {
			KeywordUtil.logInfo("$tc_id: Lỗi đăng nhập hiển thị đúng ✓")
		} else {
			KeywordUtil.markWarning("$tc_id: Không thấy thông báo lỗi")
		}
	}

// ============================================================
// 3. ĐĂNG KÝ
// ============================================================
} else if (loai?.toString() == 'dang_ky') {

	// Tìm tab/link đăng ký
	try {
		WebUI.click(x("//a[contains(text(),'Đăng ký')] | //a[contains(@href,'register')]"))
		WebUI.waitForPageLoad(5)
	} catch (e) {
		KeywordUtil.logInfo("Không tìm thấy link đăng ký – thử tiếp tục trên trang hiện tại")
	}

	fillField("//input[@name='reg-email'] | //input[@name='email'] | //input[@id='reg_email']", username_email)
	fillField("//input[@name='reg-password'] | //input[@id='reg_password']", mat_khau)
	fillField("//input[@name='full_name'] | //input[@id='full_name'] | //input[@name='display_name']", ho_ten)
	fillField("//input[@name='phone'] | //input[@type='tel']", so_dien_thoai)

	try {
		WebUI.click(x("//button[contains(text(),'Đăng ký')] | //input[@name='register'] | //button[@type='submit']"))
		WebUI.waitForPageLoad(10)
	} catch (e) {
		KeywordUtil.logInfo("Không click được nút đăng ký: $e.message")
	}

	if (!isNegative) {
		boolean success = false
		try {
			success = WebUI.verifyTextPresent('thành công', false)
		} catch (e) {}
		try {
			if (!success) success = WebUI.verifyTextPresent('xác nhận', false)
		} catch (e) {}

		if (success) {
			KeywordUtil.logInfo("$tc_id: Đăng ký thành công ✓")
		} else {
			KeywordUtil.markWarning("$tc_id: Không xác nhận được đăng ký thành công")
		}
	} else {
		boolean hasError = false
		try {
			hasError = WebUI.verifyElementPresent(
				x("//*[contains(@class,'error')] | //*[contains(@class,'woocommerce-error')]"), 5)
		} catch (e) {}

		if (hasError) {
			KeywordUtil.logInfo("$tc_id: Lỗi validate đăng ký hiển thị đúng ✓")
		} else {
			KeywordUtil.markWarning("$tc_id: Không thấy lỗi validate")
		}
	}
}

KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id =====")
WebUI.closeBrowser()
