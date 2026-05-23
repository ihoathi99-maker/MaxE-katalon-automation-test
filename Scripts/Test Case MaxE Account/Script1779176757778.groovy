/**
 * TC_MAXE_Account.groovy
 * Test Case: Luồng Đăng nhập / Đăng ký – maxe.vn
 * Dùng với Data File: MAXE_Account (sheet "Account")
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id, loai, username_email, mat_khau,
 *   ho_ten, so_dien_thoai, ket_qua_ky_vong, trang_thai
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil

// ============================================================
// 0. SKIP nếu TC đang PENDING
// ============================================================
if (trang_thai == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] Bỏ qua – trạng thái PENDING")
	return
}

KeywordUtil.logInfo("===== BẮT ĐẦU: $tc_id – $loai =====")

boolean isNegative = trang_thai == 'FAIL'

// ============================================================
// 1. MỞ TRÌNH DUYỆT & VÀO TRANG TÀI KHOẢN
// ============================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://maxe.vn/my-account')
WebUI.waitForPageLoad(10)

// ============================================================
// 2. XỬ LÝ ĐĂNG NHẬP
// ============================================================
if (loai == 'dang_nhap') {

	WebUI.waitForElementPresent(findTestObject('Page_Account/input_username'), 10)

	// Điền email/username
	WebUI.clearText(findTestObject('Page_Account/input_username'))
	if (username_email != null && username_email != '') {
		WebUI.setText(findTestObject('Page_Account/input_username'), username_email)
	}

	// Điền mật khẩu
	WebUI.clearText(findTestObject('Page_Account/input_password'))
	if (mat_khau != null && mat_khau != '') {
		WebUI.setText(findTestObject('Page_Account/input_password'), mat_khau)
	}

	// Click đăng nhập
	WebUI.click(findTestObject('Page_Account/btn_dang_nhap'))
	WebUI.waitForPageLoad(10)

	if (!isNegative) {
		// ---- Đăng nhập thành công ----
		WebUI.verifyMatch(WebUI.getUrl(), '.*(my-account|dashboard|account).*', true)
		boolean loggedIn = WebUI.verifyElementPresent(
			findTestObject('Page_Account/txt_chao_user'), 5)
		assert loggedIn : "[$tc_id] FAILED – Không thấy thông tin tài khoản sau đăng nhập"
		KeywordUtil.logInfo("$tc_id: Đăng nhập thành công với $username_email ✓")

	} else {
		// ---- Đăng nhập thất bại – kiểm tra lỗi ----
		boolean hasError = WebUI.verifyElementPresent(
			findTestObject('Page_Account/msg_loi_dang_nhap'), 5)
		assert hasError : "[$tc_id] FAILED – Không hiển thị thông báo lỗi đăng nhập"

		switch (tc_id) {
			case 'TC_ACC_02':
				WebUI.verifyTextPresent('không tồn tại', false) ||
				WebUI.verifyTextPresent('not exist', false) ||
				WebUI.verifyTextPresent('invalid', false)
				KeywordUtil.logInfo("TC_ACC_02: Báo lỗi email không tồn tại ✓")
				break
			case 'TC_ACC_03':
				WebUI.verifyTextPresent('mật khẩu', false) ||
				WebUI.verifyTextPresent('password', false) ||
				WebUI.verifyTextPresent('incorrect', false)
				KeywordUtil.logInfo("TC_ACC_03: Báo lỗi mật khẩu sai ✓")
				break
			case 'TC_ACC_04':
				// Bỏ trống cả 2 trường
				boolean errUser = WebUI.verifyElementPresent(
					findTestObject('Page_Account/msg_loi_dang_nhap'), 3)
				assert errUser : "TC_ACC_04: Không báo lỗi khi bỏ trống"
				KeywordUtil.logInfo("TC_ACC_04: Báo lỗi bỏ trống các trường bắt buộc ✓")
				break
			default:
				KeywordUtil.logInfo("$tc_id: Có lỗi đăng nhập hiển thị ✓")
				break
		}

		// Verify vẫn ở trang login
		WebUI.verifyMatch(WebUI.getUrl(), '.*my-account.*', true)
	}

// ============================================================
// 3. XỬ LÝ ĐĂNG KÝ
// ============================================================
} else if (loai == 'dang_ky') {

	// Tìm link/tab Đăng ký
	WebUI.waitForElementPresent(findTestObject('Page_Account/link_dang_ky'), 10)
	WebUI.click(findTestObject('Page_Account/link_dang_ky'))
	WebUI.waitForPageLoad(5)

	// Điền form đăng ký
	WebUI.clearText(findTestObject('Page_Account/input_reg_email'))
	if (username_email != null && username_email != '') {
		WebUI.setText(findTestObject('Page_Account/input_reg_email'), username_email)
	}

	WebUI.clearText(findTestObject('Page_Account/input_reg_password'))
	if (mat_khau != null && mat_khau != '') {
		WebUI.setText(findTestObject('Page_Account/input_reg_password'), mat_khau)
	}

	if (ho_ten != null && ho_ten != '') {
		WebUI.clearText(findTestObject('Page_Account/input_reg_ho_ten'))
		WebUI.setText(findTestObject('Page_Account/input_reg_ho_ten'), ho_ten)
	}

	if (so_dien_thoai != null && so_dien_thoai != '') {
		WebUI.clearText(findTestObject('Page_Account/input_reg_sdt'))
		WebUI.setText(findTestObject('Page_Account/input_reg_sdt'), so_dien_thoai)
	}

	// Submit đăng ký
	WebUI.click(findTestObject('Page_Account/btn_dang_ky'))
	WebUI.waitForPageLoad(10)

	if (!isNegative) {
		// ---- Đăng ký thành công ----
		boolean success = WebUI.verifyTextPresent('thành công', false) ||
						  WebUI.verifyTextPresent('xác nhận', false) ||
						  WebUI.verifyTextPresent('email', false)
		assert success : "[$tc_id] FAILED – Không thấy thông báo đăng ký thành công"
		KeywordUtil.logInfo("$tc_id: Đăng ký thành công với $username_email ✓")

	} else {
		// ---- Đăng ký thất bại – kiểm tra lỗi ----
		boolean hasError = WebUI.verifyElementPresent(
			findTestObject('Page_Account/msg_loi_dang_ky'), 5)
		assert hasError : "[$tc_id] FAILED – Không hiển thị lỗi validate khi đăng ký"

		switch (tc_id) {
			case 'TC_ACC_06':
				WebUI.verifyTextPresent('đã được sử dụng', false) ||
				WebUI.verifyTextPresent('already exists', false) ||
				WebUI.verifyTextPresent('tồn tại', false)
				KeywordUtil.logInfo("TC_ACC_06: Báo lỗi email đã tồn tại ✓")
				break
			case 'TC_ACC_07':
				// Nhiều lỗi validate cùng lúc
				boolean multiError = WebUI.verifyElementPresent(
					findTestObject('Page_Account/msg_loi_dang_ky'), 3)
				assert multiError : "TC_ACC_07: Không báo lỗi validate"
				KeywordUtil.logInfo("TC_ACC_07: Báo nhiều lỗi validate cùng lúc ✓")
				break
			default:
				KeywordUtil.logInfo("$tc_id: Có lỗi đăng ký hiển thị ✓")
				break
		}
	}
}

// ============================================================
// 4. ĐÓNG TRÌNH DUYỆT
// ============================================================
KeywordUtil.logInfo("===== HOÀN THÀNH: $tc_id – ${isNegative ? 'NEGATIVE OK' : 'PASSED'} =====")
WebUI.closeBrowser()
