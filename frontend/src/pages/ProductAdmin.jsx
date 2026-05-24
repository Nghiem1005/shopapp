import { useContext, useEffect, useState } from 'react';
import { AuthContext, fetchJson } from '../api';

const PAGE_SIZE = 5;

const emptyForm = {
  name: '',
  description: '',
  price: '',
  stock: '',
  category: '',
  imageUrl: '',
};

export default function ProductAdmin() {
  const { authToken } = useContext(AuthContext);
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  useEffect(() => {
    loadProducts(0);
  }, [authToken]);

  const loadProducts = async (nextPage = page) => {
    try {
      const data = await fetchJson('/api/products', authToken, {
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

  const handleChange = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }));
  };

  const handleSave = async (event) => {
    event.preventDefault();
    try {
      const body = {
        name: form.name,
        description: form.description,
        price: parseFloat(form.price),
        stock: parseInt(form.stock, 10),
        category: form.category,
        imageUrl: form.imageUrl,
      };
      const method = editingId ? 'PUT' : 'POST';
      const path = editingId ? `/api/products/${editingId}` : '/api/products';
      await fetchJson(path, authToken, {
        method,
        body: JSON.stringify(body),
      });
      setMessage(editingId ? 'Cập nhật sản phẩm thành công.' : 'Thêm sản phẩm thành công.');
      setError('');
      setForm(emptyForm);
      setEditingId(null);
      setPage(0);
      loadProducts(0);
    } catch (err) {
      setError(err.message);
      setMessage('');
    }
  };

  const handleEdit = (product) => {
    setEditingId(product.id);
    setForm({
      name: product.name || '',
      description: product.description || '',
      price: product.price || '',
      stock: product.stock || '',
      category: product.category || '',
      imageUrl: product.imageUrl || '',
    });
    setMessage('');
    setError('');
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Bạn có chắc muốn xóa sản phẩm này?')) {
      return;
    }
    try {
      await fetchJson(`/api/products/${id}`, authToken, { method: 'DELETE' });
      setPage(0);
      loadProducts(0);
      setMessage('Xóa sản phẩm thành công.');
      setError('');
    } catch (err) {
      setError(err.message);
      setMessage('');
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
    <main className="page admin-page">
      <section className="section card">
        <h2>Quản lý sản phẩm</h2>
        <p>Thêm, sửa hoặc xóa sản phẩm trong cửa hàng.</p>
        {message && <div className="success-text">{message}</div>}
        {error && <div className="error-text">{error}</div>}
        <div className="product-admin-stack">
          <div className="card form-card product-admin-form-card">
            <div className="section-header">
              <h3>{editingId ? 'Sửa sản phẩm' : 'Thêm sản phẩm mới'}</h3>
              <span className="page-summary">Điền thông tin bên dưới</span>
            </div>
            <form onSubmit={handleSave} className="form-grid">
              <label>
                Tên sản phẩm
                <input
                  value={form.name}
                  onChange={(e) => handleChange('name', e.target.value)}
                  required
                />
              </label>
              <label>
                Mô tả
                <textarea
                  value={form.description}
                  onChange={(e) => handleChange('description', e.target.value)}
                />
              </label>
              <div className="product-admin-form-row">
                <label>
                  Giá
                  <input
                    type="number"
                    min="0"
                    step="0.01"
                    value={form.price}
                    onChange={(e) => handleChange('price', e.target.value)}
                    required
                  />
                </label>
                <label>
                  Tồn kho
                  <input
                    type="number"
                    min="0"
                    value={form.stock}
                    onChange={(e) => handleChange('stock', e.target.value)}
                    required
                  />
                </label>
              </div>
              <div className="product-admin-form-row">
                <label>
                  Danh mục
                  <input
                    value={form.category}
                    onChange={(e) => handleChange('category', e.target.value)}
                  />
                </label>
                <label>
                  Ảnh URL
                  <input
                    value={form.imageUrl}
                    onChange={(e) => handleChange('imageUrl', e.target.value)}
                  />
                </label>
              </div>
              <div className="form-actions">
                <button type="submit">Lưu</button>
                <button
                  type="button"
                  className="button-secondary"
                  onClick={() => {
                    setEditingId(null);
                    setForm(emptyForm);
                    setError('');
                    setMessage('');
                  }}
                >
                  Hủy
                </button>
              </div>
            </form>
          </div>
          <div className="card list-card product-admin-list-card">
            <div className="section-header">
              <h3>Danh sách sản phẩm</h3>
              <span className="page-summary">Tổng: {totalElements}</span>
            </div>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Tên</th>
                    <th>Giá</th>
                    <th>Tồn kho</th>
                    <th>Danh mục</th>
                    <th>Hành động</th>
                  </tr>
                </thead>
                <tbody>
                  {products.map((product) => (
                    <tr key={product.id}>
                      <td>{product.id}</td>
                      <td>{product.name}</td>
                      <td>{product.price}</td>
                      <td>{product.stock}</td>
                      <td>{product.category}</td>
                      <td>
                        <button onClick={() => handleEdit(product)}>Sửa</button>
                        <button className="button-secondary" onClick={() => handleDelete(product.id)}>
                          Xóa
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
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
          </div>
        </div>
      </section>
    </main>
  );
}
