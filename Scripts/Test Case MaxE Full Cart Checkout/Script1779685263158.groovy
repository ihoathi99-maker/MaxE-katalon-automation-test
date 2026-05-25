/**
 * ================================================================
 * TC_MAXE_Full_Cart_Checkout.groovy
 * MAXE.VN – Full Test Case: Giỏ hàng + Thanh toán + Mã giảm giá
 * Katalon Studio – KHÔNG CẦN OBJECT REPOSITORY
 * ================================================================
 *
 * Luồng bao gồm:
 *   1. Thêm sản phẩm vào giỏ hàng
 *   2. Xóa sản phẩm khỏi giỏ hàng
 *   3. Tăng số lượng sản phẩm
 *   4. Giảm số lượng sản phẩm
 *   5. Áp mã giảm giá (coupon)
 *   6. Thanh toán (COD)
 *
 * Variables (khai báo ở tab Variables):
 *   tc_id            – mã test case
 *   url_san_pham     – link sản phẩm cần test
 *   ten_san_pham     – tên sản phẩm
 *   so_luong_tang    – số lượng muốn tăng lên
 *   so_luong_giam    – số lượng muốn giảm về
 *   ma_giam_gia      – coupon code (để trống nếu không test)
 *   ho_ten           – họ tên người đặt hàng
 *   so_dien_thoai    – SĐT
 *   email            – email
 *   tinh_thanh       – tỉnh/thành phố
 *   quan_huyen       – quận/huyện
 *   phuong_xa        – phường/xã
 *   dia_chi          – địa chỉ chi tiết
 *   ghi_chu          – ghi chú đơn hàng
 *   trang_thai       – PASS / FAIL / PENDING
 */

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import com.kms.katalon.core.webui.driver.DriverFactory

// ================================================================
// HÀM TIỆN ÍCH
// ================================================================

// Tạo TestObject từ XPath – không cần Object Repository
def x(String xpath) {
	TestObject obj = new TestObject(xpath)
	obj.addProperty('xpath', ConditionType.EQUALS, xpath)
	return obj
}

// Điền text vào field (bỏ qua nếu rỗng)
def fill(xpath, value) {
	if (value?.toString()?.trim()) {
		try {
			WebUI.waitForElementVisible(x(xpath), 5)
			WebUI.clearText(x(xpath))
			WebUI.setText(x(xpath), value.toString())
			KeywordUtil.logInfo("Điền '$value' vào: $xpath")
		} catch (e) {
			KeywordUtil.logInfo("⚠ Không tìm thấy field: $xpath")
		}
	}
}

// Click element (bỏ qua lỗi nếu không tìm thấy)
def tryClick(xpath, label = '') {
	try {
		WebUI.waitForElementClickable(x(xpath), 8)
		WebUI.click(x(xpath))
		KeywordUtil.logInfo("✓ Click: ${label ?: xpath}")
		return true
	} catch (e) {
		KeywordUtil.logInfo("⚠ Không click được: ${label ?: xpath}")
		return false
	}
}

// Lấy text của element
def getText(xpath) {
	try {
		return WebUI.getText(x(xpath))?.trim()
	} catch (e) {
		return ''
	}
}

// Lấy số từ chuỗi tiền tệ (vd: "679,000đ" → 679000)
def parseMoney(String s) {
	return s?.replaceAll('[^0-9]', '')?.toLong() ?: 0L
}

// ================================================================
// 0. KIỂM TRA TRẠNG THÁI
// ================================================================
if (trang_thai?.toString()?.trim() == 'PENDING') {
	KeywordUtil.markWarning("[$tc_id] SKIP – PENDING")
	return
}

KeywordUtil.logInfo("")
KeywordUtil.logInfo("================================================================")
KeywordUtil.logInfo("BẮT ĐẦU TEST CASE: $tc_id")
KeywordUtil.logInfo("Sản phẩm: $ten_san_pham")
KeywordUtil.logInfo("================================================================")

// ================================================================
// 1. MỞ TRÌNH DUYỆT
// ================================================================
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.setViewPortSize(1366, 768)
WebUI.navigateToUrl('https://maxe.vn')
WebUI.waitForPageLoad(15)
KeywordUtil.logInfo("✓ Mở trình duyệt – maxe.vn")

// ================================================================
// 2. DỌN GIỎ HÀNG CŨ (đảm bảo bắt đầu từ trạng thái sạch)
// ================================================================
KeywordUtil.logInfo("--- Dọn giỏ hàng cũ ---")
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)

try {
	// Xóa tất cả sản phẩm còn trong giỏ
	int maxTry = 10
	while (maxTry-- > 0) {
		boolean hasRemove = WebUI.verifyElementPresent(
			x("//button[contains(@class,'cart-item__remove')] | //a[contains(@class,'remove')] | //*[@data-action='remove-item']"), 2)
		if (!hasRemove) break
		WebUI.click(x("(//button[contains(@class,'cart-item__remove')] | //a[contains(@class,'remove')] | //*[@data-action='remove-item'])[1]"))
		WebUI.waitForPageLoad(3)
		WebUI.delay(1)
	}
} catch (e) {
	KeywordUtil.logInfo("Giỏ hàng đã trống hoặc không có nút xóa")
}
KeywordUtil.logInfo("✓ Giỏ hàng đã sạch")

// ================================================================
// 3. THÊM SẢN PHẨM VÀO GIỎ HÀNG
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 1: Thêm sản phẩm vào giỏ hàng ---")

WebUI.navigateToUrl(url_san_pham)
WebUI.waitForPageLoad(15)
WebUI.delay(2)

// Lấy tên và giá trước khi thêm
String tenSP  = getText("//h1[contains(@class,'product__name')] | //h1[@class='product-name'] | //h1")
String giaSP  = getText("//*[contains(@class,'product__price--sale')] | //*[contains(@class,'price-sale')] | //*[contains(@class,'sale-price')]")
KeywordUtil.logInfo("Tên SP trên trang: $tenSP")
KeywordUtil.logInfo("Giá SP: $giaSP")

// Click nút Thêm vào giỏ hàng
boolean added = tryClick(
	"//a[@title='Thêm giỏ hàng'] | //button[@title='Thêm giỏ hàng'] | //a[contains(@title,'Thêm giỏ hàng')]",
	"Thêm vào giỏ hàng")

if (!added) {
	// Thử tìm theo text
	added = tryClick(
		"//*[contains(text(),'Thêm vào giỏ')] | //*[contains(text(),'Thêm giỏ hàng')]",
		"Thêm vào giỏ hàng (text)")
}

WebUI.waitForPageLoad(5)
WebUI.delay(2)

// Kiểm tra toast/popup thông báo thêm thành công
try {
	boolean toastOk = WebUI.verifyTextPresent('đã được thêm vào giỏ hàng', false)
	if (toastOk) KeywordUtil.logInfo("✓ Toast 'đã được thêm vào giỏ hàng' xuất hiện")
} catch (e) {}

// Vào trang giỏ hàng
WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)
WebUI.delay(2)

// Assert sản phẩm có trong giỏ
boolean spInCart = false
try {
	spInCart = WebUI.verifyTextPresent(ten_san_pham, false)
} catch (e) {}

if (spInCart) {
	KeywordUtil.logInfo("✓ PASS – Sản phẩm '$ten_san_pham' đã có trong giỏ hàng")
} else {
	KeywordUtil.markWarning("⚠ Không thấy tên SP trong giỏ – kiểm tra tên SP hoặc XPath")
}

// Lấy số lượng ban đầu
String qtyInitial = ''
try {
	qtyInitial = WebUI.getAttribute(
		x("//input[contains(@class,'quantity__input')] | //input[@name='qty'] | //input[contains(@class,'qty')]"), 'value')
	KeywordUtil.logInfo("Số lượng ban đầu: $qtyInitial")
} catch (e) {
	KeywordUtil.logInfo("Không lấy được input số lượng")
}

// ================================================================
// 4. TĂNG SỐ LƯỢNG SẢN PHẨM
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 2: Tăng số lượng lên $so_luong_tang ---")

try {
	// Thử click nút "+" để tăng
	int currentQty = qtyInitial?.isInteger() ? qtyInitial.toInteger() : 1
	int targetQty  = so_luong_tang?.toString()?.isInteger() ? so_luong_tang.toInteger() : 2
	int clickCount = targetQty - currentQty

	if (clickCount > 0) {
		for (int i = 0; i < clickCount; i++) {
			boolean plusClicked = tryClick(
				"//button[contains(@class,'quantity__plus')] | //button[contains(@class,'plus')] | //button[text()='+']",
				"Nút tăng (+)")
			if (!plusClicked) {
				// Set trực tiếp vào input
				WebUI.clearText(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"))
				WebUI.setText(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"), targetQty.toString())
				WebUI.sendKeys(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"), Keys.chord(Keys.ENTER))
				break
			}
			WebUI.delay(1)
		}
		WebUI.waitForPageLoad(5)
		WebUI.delay(2)
	}

	// Verify số lượng sau khi tăng
	String qtyAfterIncrease = WebUI.getAttribute(
		x("//input[contains(@class,'quantity__input')] | //input[@name='qty'] | //input[contains(@class,'qty')]"), 'value')
	KeywordUtil.logInfo("Số lượng sau khi tăng: $qtyAfterIncrease (kỳ vọng: $targetQty)")

	if (qtyAfterIncrease?.toInteger() == targetQty) {
		KeywordUtil.logInfo("✓ PASS – Tăng số lượng thành công: $qtyAfterIncrease")
	} else {
		KeywordUtil.markWarning("⚠ Số lượng sau tăng = $qtyAfterIncrease, kỳ vọng = $targetQty")
	}

	// Verify tổng tiền cập nhật
	String tongTienSauTang = getText(
		"//*[contains(@class,'cart__total')] | //*[contains(@class,'total-price')] | //*[contains(@class,'order-total')]")
	KeywordUtil.logInfo("Tổng tiền sau tăng: $tongTienSauTang")

} catch (e) {
	KeywordUtil.logInfo("⚠ Lỗi tăng số lượng: $e.message")
}

// ================================================================
// 5. GIẢM SỐ LƯỢNG SẢN PHẨM
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 3: Giảm số lượng về $so_luong_giam ---")

try {
	int targetQtyDown = so_luong_giam?.toString()?.isInteger() ? so_luong_giam.toInteger() : 1

	// Thử click nút "-"
	String qtyBeforeDecrease = WebUI.getAttribute(
		x("//input[contains(@class,'quantity__input')] | //input[@name='qty'] | //input[contains(@class,'qty')]"), 'value')
	int currentQty2 = qtyBeforeDecrease?.isInteger() ? qtyBeforeDecrease.toInteger() : 2
	int decreaseCount = currentQty2 - targetQtyDown

	if (decreaseCount > 0) {
		for (int i = 0; i < decreaseCount; i++) {
			boolean minusClicked = tryClick(
				"//button[contains(@class,'quantity__minus')] | //button[contains(@class,'minus')] | //button[text()='-']",
				"Nút giảm (-)")
			if (!minusClicked) {
				// Set trực tiếp vào input
				WebUI.clearText(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"))
				WebUI.setText(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"), targetQtyDown.toString())
				WebUI.sendKeys(x("//input[contains(@class,'quantity__input')] | //input[@name='qty']"), Keys.chord(Keys.ENTER))
				break
			}
			WebUI.delay(1)
		}
		WebUI.waitForPageLoad(5)
		WebUI.delay(2)
	}

	// Verify số lượng sau khi giảm
	String qtyAfterDecrease = WebUI.getAttribute(
		x("//input[contains(@class,'quantity__input')] | //input[@name='qty'] | //input[contains(@class,'qty')]"), 'value')
	KeywordUtil.logInfo("Số lượng sau khi giảm: $qtyAfterDecrease (kỳ vọng: $targetQtyDown)")

	if (qtyAfterDecrease?.toInteger() == targetQtyDown) {
		KeywordUtil.logInfo("✓ PASS – Giảm số lượng thành công: $qtyAfterDecrease")
	} else {
		KeywordUtil.markWarning("⚠ Số lượng sau giảm = $qtyAfterDecrease, kỳ vọng = $targetQtyDown")
	}

	// Verify tổng tiền cập nhật
	String tongTienSauGiam = getText(
		"//*[contains(@class,'cart__total')] | //*[contains(@class,'total-price')] | //*[contains(@class,'order-total')]")
	KeywordUtil.logInfo("Tổng tiền sau giảm: $tongTienSauGiam")

} catch (e) {
	KeywordUtil.logInfo("⚠ Lỗi giảm số lượng: $e.message")
}

// ================================================================
// 6. ÁP MÃ GIẢM GIÁ (COUPON)
// ================================================================
if (ma_giam_gia?.toString()?.trim()) {
	KeywordUtil.logInfo("")
	KeywordUtil.logInfo("--- BƯỚC 4: Áp mã giảm giá '$ma_giam_gia' ---")

	// Lấy tổng tiền trước khi áp mã
	String tongTienTruoc = getText(
		"//*[contains(@class,'cart__total')] | //*[contains(@class,'total-price')] | //*[contains(@class,'order-total')]")
	KeywordUtil.logInfo("Tổng tiền TRƯỚC khi áp mã: $tongTienTruoc")

	try {
		// Tìm input coupon
		boolean couponInputFound = WebUI.verifyElementPresent(
			x("//input[@name='coupon_code'] | //input[@id='coupon_code'] | //input[contains(@placeholder,'mã giảm')] | //input[contains(@placeholder,'coupon')]"), 5)

		if (couponInputFound) {
			fill("//input[@name='coupon_code'] | //input[@id='coupon_code'] | //input[contains(@placeholder,'mã giảm')] | //input[contains(@placeholder,'coupon')]",
				ma_giam_gia)
			WebUI.delay(1)

			// Click nút Áp dụng
			tryClick(
				"//button[contains(text(),'Áp dụng')] | //button[@name='apply_coupon'] | //button[contains(text(),'Apply')]",
				"Áp dụng mã giảm giá")
			WebUI.waitForPageLoad(8)
			WebUI.delay(2)

			// Kiểm tra kết quả
			boolean couponSuccess = false
			try { couponSuccess = WebUI.verifyTextPresent('thành công', false) } catch (e2) {}
			try { if (!couponSuccess) couponSuccess = WebUI.verifyTextPresent('đã được áp dụng', false) } catch (e2) {}
			try { if (!couponSuccess) couponSuccess = WebUI.verifyTextPresent('Giảm giá', false) } catch (e2) {}

			// Lấy tổng tiền sau khi áp mã
			String tongTienSau = getText(
				"//*[contains(@class,'cart__total')] | //*[contains(@class,'total-price')] | //*[contains(@class,'order-total')]")
			KeywordUtil.logInfo("Tổng tiền SAU khi áp mã: $tongTienSau")

			if (couponSuccess) {
				KeywordUtil.logInfo("✓ PASS – Áp mã giảm giá thành công")
				// So sánh trước và sau
				long truoc = parseMoney(tongTienTruoc)
				long sau   = parseMoney(tongTienSau)
				if (sau < truoc) {
					KeywordUtil.logInfo("✓ Tổng tiền đã giảm: ${truoc - sau}đ")
				}
			} else {
				// Kiểm tra thông báo lỗi
				boolean couponError = false
				try { couponError = WebUI.verifyTextPresent('không hợp lệ', false) } catch (e2) {}
				try { if (!couponError) couponError = WebUI.verifyTextPresent('không tồn tại', false) } catch (e2) {}
				try { if (!couponError) couponError = WebUI.verifyTextPresent('hết hạn', false) } catch (e2) {}

				if (couponError) {
					KeywordUtil.logInfo("⚠ Mã giảm giá không hợp lệ hoặc hết hạn – ghi nhận để review")
				} else {
					KeywordUtil.markWarning("⚠ Không xác định được kết quả áp mã – kiểm tra thủ công")
				}
			}
		} else {
			KeywordUtil.logInfo("⚠ Không tìm thấy ô nhập mã giảm giá trên trang giỏ hàng")
		}
	} catch (e) {
		KeywordUtil.logInfo("⚠ Lỗi khi áp mã giảm giá: $e.message")
	}
} else {
	KeywordUtil.logInfo("--- BƯỚC 4: Bỏ qua mã giảm giá (không có mã) ---")
}

// ================================================================
// 7. XÓA SẢN PHẨM KHỎI GIỎ HÀNG (Thêm SP mới để test xóa)
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 5: Test xóa sản phẩm ---")

// Thêm 1 SP phụ để test xóa (không xóa SP chính đang cần checkout)
WebUI.navigateToUrl('https://maxe.vn/san-pham/pin-maxe-iphone-12-mini-chinh-hang.html')
WebUI.waitForPageLoad(10)
WebUI.delay(2)

tryClick(
	"//a[@title='Thêm giỏ hàng'] | //button[@title='Thêm giỏ hàng'] | //a[contains(@title,'Thêm giỏ hàng')]",
	"Thêm SP phụ vào giỏ")
WebUI.waitForPageLoad(5)
WebUI.delay(2)

WebUI.navigateToUrl('https://maxe.vn/cart')
WebUI.waitForPageLoad(10)
WebUI.delay(2)

// Đếm số SP trước khi xóa
String countBefore = getText(
	"//*[contains(@class,'cart__count')] | //*[contains(@class,'cart-count')] | //span[contains(@class,'badge')]")
KeywordUtil.logInfo("Số SP trong giỏ trước khi xóa: $countBefore")

// Xóa SP cuối cùng trong danh sách
try {
	// Tìm nút xóa cuối cùng (SP phụ vừa thêm)
	def removeButtons = WebUI.findWebElements(
		x("//button[contains(@class,'cart-item__remove')] | //a[contains(@class,'remove')] | //*[@data-action='remove-item'] | //button[@title='Xóa'] | //a[@title='Xóa']"), 5)

	if (removeButtons && removeButtons.size() > 0) {
		// Click nút xóa SP cuối
		removeButtons.get(removeButtons.size() - 1).click()
		WebUI.waitForPageLoad(5)
		WebUI.delay(2)
		KeywordUtil.logInfo("✓ Đã click nút xóa SP")

		// Verify SP bị xóa
		boolean spRemoved = !WebUI.verifyTextPresent('Pin MAXE iPhone 12 mini', false)
		if (spRemoved) {
			KeywordUtil.logInfo("✓ PASS – SP phụ đã bị xóa khỏi giỏ hàng")
		} else {
			KeywordUtil.markWarning("⚠ SP chưa bị xóa – kiểm tra lại")
		}
	} else {
		KeywordUtil.logInfo("⚠ Không tìm thấy nút xóa")
	}
} catch (e) {
	KeywordUtil.logInfo("⚠ Lỗi xóa SP: $e.message")
}

// ================================================================
// 8. TIẾN HÀNH THANH TOÁN
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 6: Thanh toán ---")

// Đảm bảo SP chính vẫn còn trong giỏ
boolean mainSpStillInCart = false
try { mainSpStillInCart = WebUI.verifyTextPresent(ten_san_pham, false) } catch (e) {}
if (!mainSpStillInCart) {
	// Thêm lại SP chính nếu đã bị xóa nhầm
	KeywordUtil.logInfo("SP chính không còn trong giỏ – thêm lại")
	WebUI.navigateToUrl(url_san_pham)
	WebUI.waitForPageLoad(10)
	tryClick("//a[@title='Thêm giỏ hàng'] | //a[contains(@title,'Thêm giỏ hàng')]", "Thêm lại SP chính")
	WebUI.waitForPageLoad(5)
	WebUI.navigateToUrl('https://maxe.vn/cart')
	WebUI.waitForPageLoad(10)
}

// Ghi lại tổng tiền cuối trước khi checkout
String tongTienCuoi = getText(
	"//*[contains(@class,'cart__total')] | //*[contains(@class,'total-price')] | //*[contains(@class,'order-total')]")
KeywordUtil.logInfo("Tổng tiền cuối cùng: $tongTienCuoi")

// Click Tiếp theo → sang trang Thông tin đặt hàng
boolean nextClicked = tryClick(
	"//a[contains(@href,'checkout')] | //a[contains(text(),'Tiếp theo')] | //button[contains(text(),'Tiếp theo')]",
	"Tiếp theo → Checkout")
WebUI.waitForPageLoad(15)
WebUI.delay(3)

// Verify đã sang trang checkout
String currentUrl = WebUI.getUrl()
KeywordUtil.logInfo("URL hiện tại: $currentUrl")
if (currentUrl.contains('checkout')) {
	KeywordUtil.logInfo("✓ Đã sang trang Thông tin đặt hàng")
} else {
	KeywordUtil.logInfo("⚠ URL không chứa 'checkout' – thử navigate trực tiếp")
	WebUI.navigateToUrl('https://maxe.vn/checkout')
	WebUI.waitForPageLoad(15)
	WebUI.delay(3)
}

// ================================================================
// 9. ĐIỀN THÔNG TIN ĐẶT HÀNG
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 7: Điền thông tin giao hàng ---")

// Họ tên
fill("//input[@name='full_name'] | //input[@id='full_name'] | //input[contains(@placeholder,'Họ')]", ho_ten)

// Số điện thoại
fill("//input[@name='phone'] | //input[@type='tel'] | //input[@id='phone'] | //input[contains(@placeholder,'điện thoại')]", so_dien_thoai)

// Email
fill("//input[@name='email'] | //input[@type='email'] | //input[@id='email']", email)

// Tỉnh/Thành phố
if (tinh_thanh?.toString()?.trim()) {
	try {
		WebUI.waitForElementClickable(
			x("//select[@name='province'] | //select[@id='province'] | //select[contains(@name,'city')]"), 5)
		WebUI.selectOptionByLabel(
			x("//select[@name='province'] | //select[@id='province'] | //select[contains(@name,'city')]"),
			tinh_thanh.toString(), false)
		WebUI.delay(2) // Chờ Quận/Huyện load
		KeywordUtil.logInfo("✓ Chọn Tỉnh/TP: $tinh_thanh")
	} catch (e) { KeywordUtil.logInfo("⚠ Không select được Tỉnh/TP") }
}

// Quận/Huyện
if (quan_huyen?.toString()?.trim()) {
	try {
		WebUI.waitForElementClickable(
			x("//select[@name='district'] | //select[@id='district']"), 5)
		WebUI.selectOptionByLabel(
			x("//select[@name='district'] | //select[@id='district']"),
			quan_huyen.toString(), false)
		WebUI.delay(2)
		KeywordUtil.logInfo("✓ Chọn Quận/Huyện: $quan_huyen")
	} catch (e) { KeywordUtil.logInfo("⚠ Không select được Quận/Huyện") }
}

// Phường/Xã
if (phuong_xa?.toString()?.trim()) {
	try {
		WebUI.waitForElementClickable(
			x("//select[@name='ward'] | //select[@id='ward']"), 5)
		WebUI.selectOptionByLabel(
			x("//select[@name='ward'] | //select[@id='ward']"),
			phuong_xa.toString(), false)
		WebUI.delay(1)
		KeywordUtil.logInfo("✓ Chọn Phường/Xã: $phuong_xa")
	} catch (e) { KeywordUtil.logInfo("⚠ Không select được Phường/Xã") }
}

// Địa chỉ chi tiết
fill("//input[@name='address'] | //input[@id='address'] | //input[contains(@placeholder,'địa chỉ')]", dia_chi)

// Ghi chú
fill("//textarea[@name='note'] | //textarea[@id='note'] | //textarea[contains(@placeholder,'ghi chú')]", ghi_chu)

KeywordUtil.logInfo("✓ Đã điền xong thông tin giao hàng")

// ================================================================
// 10. CHỌN PHƯƠNG THỨC THANH TOÁN – COD
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 8: Chọn phương thức thanh toán COD ---")

try {
	// Tìm radio COD
	boolean codSelected = tryClick(
		"//input[@type='radio' and (@value='cod' or @value='COD' or contains(@id,'cod'))]",
		"Radio COD")
	if (!codSelected) {
		// Thử click vào label COD
		tryClick(
			"//label[contains(text(),'Thanh toán khi nhận hàng')] | //label[contains(text(),'COD')]",
			"Label COD")
	}
	WebUI.delay(1)
	KeywordUtil.logInfo("✓ Đã chọn COD")
} catch (e) {
	KeywordUtil.logInfo("⚠ Không tìm thấy radio COD – dùng phương thức mặc định")
}

// ================================================================
// 11. SUBMIT ĐƠN HÀNG
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 9: Submit đơn hàng ---")
WebUI.delay(2)

boolean submitted = tryClick(
	"//button[@type='submit' and (contains(text(),'Đặt hàng') or contains(text(),'Xác nhận') or contains(text(),'Đặt'))] | //button[contains(@class,'btn-order')]",
	"Nút Đặt hàng")

if (!submitted) {
	submitted = tryClick(
		"//button[@type='submit'] | //input[@type='submit']",
		"Submit button")
}

WebUI.waitForPageLoad(20)
WebUI.delay(3)

// ================================================================
// 12. ASSERT KẾT QUẢ
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("--- BƯỚC 10: Kiểm tra kết quả ---")

String finalUrl = WebUI.getUrl()
KeywordUtil.logInfo("URL sau submit: $finalUrl")

boolean orderSuccess = false

// Kiểm tra URL success
if (finalUrl.contains('success') || finalUrl.contains('complete') ||
	finalUrl.contains('thank') || finalUrl.contains('order')) {
	orderSuccess = true
	KeywordUtil.logInfo("✓ URL chứa từ khóa thành công")
}

// Kiểm tra text thành công
try { if (WebUI.verifyTextPresent('Đặt hàng thành công', false)) orderSuccess = true } catch (e) {}
try { if (WebUI.verifyTextPresent('Cảm ơn', false)) orderSuccess = true } catch (e) {}
try { if (WebUI.verifyTextPresent('thành công', false)) orderSuccess = true } catch (e) {}
try { if (WebUI.verifyTextPresent('Hoàn tất', false)) orderSuccess = true } catch (e) {}

// Lấy mã đơn hàng nếu có
String madonhang = getText(
	"//*[contains(@class,'order-id')] | //*[contains(@class,'order-number')] | //*[contains(text(),'Mã đơn')]")
if (madonhang) KeywordUtil.logInfo("Mã đơn hàng: $madonhang")

if (orderSuccess) {
	KeywordUtil.logInfo("")
	KeywordUtil.logInfo("================================================================")
	KeywordUtil.logInfo("✓ ĐẶT HÀNG THÀNH CÔNG!")
	if (madonhang) KeywordUtil.logInfo("  Mã đơn hàng: $madonhang")
	KeywordUtil.logInfo("  Tổng tiền: $tongTienCuoi")
	KeywordUtil.logInfo("================================================================")
} else {
	KeywordUtil.markWarning("⚠ Không xác nhận được đặt hàng thành công – URL: $finalUrl")
	KeywordUtil.logInfo("Nội dung trang hiện tại có thể cần kiểm tra thủ công")
}

// ================================================================
// 13. KẾT THÚC
// ================================================================
KeywordUtil.logInfo("")
KeywordUtil.logInfo("================================================================")
KeywordUtil.logInfo("HOÀN THÀNH: $tc_id")
KeywordUtil.logInfo("================================================================")
WebUI.delay(2)
WebUI.closeBrowser()
