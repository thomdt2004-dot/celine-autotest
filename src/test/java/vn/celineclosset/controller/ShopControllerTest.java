package vn.celineclosset.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.*;

import vn.celineclosset.dao.CartDAO;
import vn.celineclosset.dao.ProductDAO;

/** UNIT TEST ProductController (/products, /product-detail) va CartController (/cart): UT17 - UT22 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ShopControllerTest {

    @Nested @DisplayName("ProductController")
    class Product extends ControllerTestBase<ProductController> {
        @Override
        protected ProductController createController() { return new ProductController(); }

        @Test @Tag("smoke") @DisplayName("UT17 - GET /product-detail?id=abc -> quay ve trang san pham, khong loi")
        void UT17_idKhongHopLe() throws Exception {
            params.put("id", "abc");
            get("/product-detail");
            assertEquals("/cc/products", redirectedTo());
        }

        @Test @DisplayName("UT18 - GET /product-detail?id=5 -> nap san pham va mo trang chi tiet")
        void UT18_chiTiet() throws Exception {
            Map<String, Object> sp = Map.of("maSP", 5, "tenSP", "Thắt Lưng Bản Nhỏ");
            when(dao(ProductDAO.class).product(5)).thenReturn(sp);
            params.put("id", "5");
            get("/product-detail");
            assertSame(sp, attrs.get("product"));
            assertEquals("product-detail.jsp", forwardedTo());
        }

        @Test @DisplayName("UT19 - [BUG] GET /products?cat=abc khong duoc lam loi he thong")
        void UT19_danhMucKhongHopLe() {
            params.put("cat", "abc");
            assertDoesNotThrow(() -> get("/products"), "BUG: products?cat=abc nem exception (NumberFormatException) -> HTTP 500");
        }
    }

    @Nested @DisplayName("CartController")
    class Cart extends ControllerTestBase<CartController> {
        @Override
        protected CartController createController() { return new CartController(); }

        @Test @DisplayName("UT20 - GET /cart chua dang nhap -> chuyen den trang dang nhap")
        void UT20_chuaDangNhap() throws Exception {
            get("/cart");
            assertEquals("/cc/login?session=expired", redirectedTo());
        }

        @Test @DisplayName("UT21 - GET /cart bang tai khoan ADMIN -> ve trang quan tri, khong co gio hang")
        void UT21_adminKhongCoGio() throws Exception {
            loginAs("ADMIN");
            get("/cart");
            assertEquals("/cc/admin/dashboard", redirectedTo());
        }

        @Test @Tag("smoke") @DisplayName("UT22 - POST /cart them san pham (size M, SL 2); Mua ngay -> sang thanh toan")
        void UT22_themVaoGio() throws Exception {
            loginAs("CUSTOMER");
            when(dao(CartDAO.class).addCart(anyInt(), anyInt(), anyInt(), any(), any())).thenReturn(77);
            params.putAll(Map.of("action", "add", "productId", "3", "quantity", "2", "selectedColor", "Đen", "selectedSize", "M"));
            post("/cart");
            verify(dao(CartDAO.class)).addCart(5, 3, 2, "Đen", "M");
            assertEquals("/cc/cart", redirectedTo());
            params.put("buyNow", "1");
            post("/cart");
            assertEquals("/cc/checkout?selectedItemId=77", redirectedTo());
        }
    }
}
