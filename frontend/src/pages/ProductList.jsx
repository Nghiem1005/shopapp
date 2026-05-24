import { useContext, useEffect, useState } from 'react';
import { AuthContext, fetchJson } from '../api';

const PAGE_SIZE = 8;

export default function ProductList() {
  const { authToken, addToCart } = useContext(AuthContext);
  const [products, setProducts] = useState([]);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  useEffect(() => {
    loadProducts(0);
  }, [authToken]);

  const loadProducts = async (nextPage = page) => {
    try {
      const data = await fetchJson('/api/products/available', authToken, {
        method: 'GET',
        params: { page: nextPage, size: PAGE_SIZE },
      });
      setProducts(data.content || []);
      setPage(data.number ?? nextPage);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
      setError('');
    } catch (err) {
      setError(err.message);
      setProducts([]);
    }
  };

  const goToPage = (nextPage) => {
    if (nextPage < 0 || nextPage >= totalPages) {
      return;
    }
    setPage(nextPage);
    loadProducts(nextPage);
  };

  return (
    <main className="page catalog-page">
      <section className="section card">
        <h2>Danh sách sản phẩm</h2>
        <p>Chọn sản phẩm còn hàng để thêm vào giỏ.</p>
        {error && <div className="error-text">{error}</div>}
        <div className="product-grid">
          {products.map((product) => (
            <article key={product.id} className="product-card">
              {product.imageUrl && <img src={product.imageUrl} alt={product.name} />}
              <div className="product-info">
                <h3>{product.name}</h3>
                <p>{product.description}</p>
                <p className="product-meta">Giá: {product.price} đ</p>
                <p className="product-meta">Tồn kho: {product.stock}</p>
                <button onClick={() => addToCart(product)}>Thêm vào giỏ</button>
              </div>
            </article>
          ))}
        </div>
        <div className="pagination-controls">
          <button
            type="button"
            className="pagination-button"
            onClick={() => goToPage(page - 1)}
            disabled={page === 0}
          >
            Trang trước
          </button>
          <span>
            Trang {page + 1} / {totalPages || 1}
          </span>
          <button
            type="button"
            className="pagination-button"
            onClick={() => goToPage(page + 1)}
            disabled={page >= totalPages - 1}
          >
            Trang sau
          </button>
        </div>
      </section>
    </main>
  );
}
