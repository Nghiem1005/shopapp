import { useContext, useEffect, useState } from 'react';
import { AuthContext, fetchJson } from '../api';

const STATUSES = ['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'];
const PAGE_SIZE = 5;

export default function OrderAdmin() {
  const { authToken } = useContext(AuthContext);
  const [orders, setOrders] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  useEffect(() => {
    setPage(0);
    loadOrders(0);
  }, [statusFilter, authToken]);

  const loadOrders = async (nextPage = page) => {
    try {
      const path = statusFilter === 'ALL' ? '/api/orders' : `/api/orders/status/${statusFilter}`;
      const data = await fetchJson(path, authToken, {
        method: 'GET',
        params: { page: nextPage, size: PAGE_SIZE },
      });
      setOrders(data.content || []);
      setPage(data.number ?? nextPage);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
      setError('');
    } catch (err) {
      setError(err.message);
      setOrders([]);
    }
  };

  const updateStatus = async (orderId, status) => {
    try {
      await fetchJson(`/api/orders/${orderId}/status`, authToken, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      });
      setMessage('Cập nhật trạng thái đơn hàng thành công.');
      loadOrders(page);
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
    loadOrders(nextPage);
  };

  return (
    <main className="page admin-page">
      <section className="section card">
        <h2>Quản lý đơn hàng</h2>
        {message && <div className="success-text">{message}</div>}
        {error && <div className="error-text">{error}</div>}
        <div className="filter-row">
          <label>
            Lọc trạng thái
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="ALL">Tất cả</option>
              {STATUSES.map((status) => (
                <option key={status} value={status}>
                  {status}
                </option>
              ))}
            </select>
          </label>
        </div>
        <div className="section-header">
          <h3>Danh sách đơn hàng</h3>
          <span className="page-summary">Tổng: {totalElements}</span>
        </div>
        <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Khách hàng</th>
                <th>Số tiền</th>
                <th>Trạng thái</th>
                <th>Ngày tạo</th>
                <th>Hành động</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td>{order.id}</td>
                  <td>{order.customerName}</td>
                  <td>{order.totalAmount}</td>
                  <td>{order.statusLabel}</td>
                  <td>{order.createdAt}</td>
                  <td>
                    <select
                      value={order.status}
                      onChange={(e) => updateStatus(order.id, e.target.value)}
                    >
                      {STATUSES.map((status) => (
                        <option key={status} value={status}>
                          {status}
                        </option>
                      ))}
                    </select>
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
      </section>
    </main>
  );
}
