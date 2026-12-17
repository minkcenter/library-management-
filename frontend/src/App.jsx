import { useMemo, useState } from 'react'
import {
  LayoutDashboard, BookOpen, Users, ArrowLeftRight, Settings, Search,
  Bell, Plus, ChevronDown, MoreHorizontal, Pencil, Trash2,
  BookMarked, Clock3, CheckCircle2, AlertCircle,
  Menu, X, CalendarDays, Filter, Download, LibraryBig, CircleHelp
} from 'lucide-react'
import './App.css'

const initialBooks = [
  { isbn: '9780132350884', title: 'Clean Code', author: 'Robert C. Martin', publisher: 'Prentice Hall', publishYear: 2008, available: true },
  { isbn: '9780201633610', title: 'Design Patterns', author: 'Erich Gamma', publisher: 'Addison-Wesley', publishYear: 1994, available: false },
  { isbn: '9780596517748', title: 'JavaScript: The Good Parts', author: 'Douglas Crockford', publisher: "O'Reilly Media", publishYear: 2008, available: true },
  { isbn: '9780134685991', title: 'Effective Java', author: 'Joshua Bloch', publisher: 'Addison-Wesley', publishYear: 2017, available: true },
  { isbn: '9780321125217', title: 'Domain-Driven Design', author: 'Eric Evans', publisher: 'Addison-Wesley', publishYear: 2003, available: false },
  { isbn: '9781617294945', title: 'Spring in Action', author: 'Craig Walls', publisher: 'Manning', publishYear: 2022, available: true },
]

const sampleReaders = [
  { id: 'RD001', name: 'Nguyễn Minh Anh', email: 'minhanh@example.com', phone: '0912 345 678', joined: '12/09/2026', status: 'Active' },
  { id: 'RD002', name: 'Trần Quốc Bảo', email: 'quocbao@example.com', phone: '0987 654 321', joined: '18/09/2026', status: 'Active' },
  { id: 'RD003', name: 'Lê Thu Hà', email: 'thuha@example.com', phone: '0905 123 456', joined: '02/10/2026', status: 'Active' },
  { id: 'RD004', name: 'Phạm Đức Long', email: 'duclong@example.com', phone: '0934 567 890', joined: '15/10/2026', status: 'Inactive' },
]
const sampleLoans = [
  { id: 'LN-2026-041', reader: 'Nguyễn Minh Anh', book: 'Design Patterns', borrow: '10/12/2026', due: '24/12/2026', status: 'Borrowing' },
  { id: 'LN-2026-040', reader: 'Trần Quốc Bảo', book: 'Domain-Driven Design', borrow: '08/12/2026', due: '22/12/2026', status: 'Borrowing' },
  { id: 'LN-2026-039', reader: 'Lê Thu Hà', book: 'Clean Code', borrow: '01/12/2026', due: '15/12/2026', status: 'Overdue' },
  { id: 'LN-2026-038', reader: 'Phạm Đức Long', book: 'Effective Java', borrow: '20/11/2026', due: '04/12/2026', status: 'Returned' },
]

const navItems = [
  { id: 'dashboard', label: 'Tổng quan', icon: LayoutDashboard },
  { id: 'books', label: 'Quản lý sách', icon: BookOpen },
  { id: 'readers', label: 'Độc giả', icon: Users },
  { id: 'loans', label: 'Mượn & trả sách', icon: ArrowLeftRight },
]

function readBooks() {
  try {
    const saved = localStorage.getItem('library-books')
    return saved ? JSON.parse(saved) : initialBooks
  } catch { return initialBooks }
}
function Status({ value }) {
  const map = {
    true: ['Còn sách', 'available'], false: ['Đang mượn', 'borrowed'],
    Active: ['Đang hoạt động', 'available'], Inactive: ['Ngừng hoạt động', 'neutral'],
    Borrowing: ['Đang mượn', 'borrowed'], Overdue: ['Quá hạn', 'overdue'], Returned: ['Đã trả', 'available'],
  }
  const [label, cls] = map[value] || [String(value), 'neutral']
  return <span className={`status ${cls}`}><i />{label}</span>
}
function Modal({ title, onClose, children }) {
  return <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
    <section className="modal">
      <div className="modal-head"><h2>{title}</h2><button className="icon-btn" onClick={onClose}><X size={19}/></button></div>
      {children}
    </section>
  </div>
}

export default function App() {
  const [page, setPage] = useState('dashboard')
  const [books, setBooks] = useState(readBooks)
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('all')
  const [modal, setModal] = useState(null)
  const [editing, setEditing] = useState(null)
  const [mobileNav, setMobileNav] = useState(false)
  const [form, setForm] = useState({ isbn: '', title: '', author: '', publisher: '', publishYear: new Date().getFullYear(), available: true })
  const [notice, setNotice] = useState('')

  const saveBooks = next => {
    setBooks(next)
    localStorage.setItem('library-books', JSON.stringify(next))
  }
  const filteredBooks = useMemo(() => books.filter(book => {
    const q = search.toLowerCase()
    const matches = [book.isbn, book.title, book.author, book.publisher].some(v => String(v || '').toLowerCase().includes(q))
    const status = filter === 'all' || (filter === 'available' ? book.available : !book.available)
    return matches && status
  }), [books, search, filter])

  const openAdd = () => {
    setEditing(null)
    setForm({ isbn: '', title: '', author: '', publisher: '', publishYear: new Date().getFullYear(), available: true })
    setModal('book')
  }
  const openEdit = book => {
    setEditing(book.isbn)
    setForm({ ...book })
    setModal('book')
  }
  const submitBook = e => {
    e.preventDefault()
    if (editing) saveBooks(books.map(b => b.isbn === editing ? form : b))
    else {
      if (books.some(b => b.isbn === form.isbn)) { setNotice('ISBN đã tồn tại trong danh sách.'); return }
      saveBooks([form, ...books])
    }
    setModal(null)
    setNotice(editing ? 'Đã cập nhật thông tin sách.' : 'Đã thêm sách mới.')
    setTimeout(() => setNotice(''), 2600)
  }
  const deleteBook = isbn => {
    if (window.confirm('Bạn có chắc chắn muốn xóa sách này?')) saveBooks(books.filter(b => b.isbn !== isbn))
  }

  const currentTitle = navItems.find(n => n.id === page)?.label || 'Cài đặt'
  return <div className="app-shell">
    <aside className={`sidebar ${mobileNav ? 'open' : ''}`}>
      <div className="brand"><div className="brand-mark"><LibraryBig size={22}/></div><div><b>Libra</b><small>LIBRARY MANAGER</small></div><button className="mobile-close icon-btn" onClick={() => setMobileNav(false)}><X/></button></div>
      <div className="nav-caption">MENU CHÍNH</div>
      <nav>{navItems.map(item => <button key={item.id} className={`nav-link ${page === item.id ? 'active' : ''}`} onClick={() => { setPage(item.id); setMobileNav(false); setSearch('') }}><item.icon size={19}/><span>{item.label}</span>{item.id === 'loans' && <em>4</em>}</button>)}</nav>
      <div className="sidebar-bottom">
        <div className="help-card"><div className="help-icon"><CircleHelp size={18}/></div><b>Cần trợ giúp?</b><p>Quản lý thư viện dễ dàng hơn với Libra.</p><button onClick={() => setNotice('Trung tâm trợ giúp sẽ được bổ sung sau.')}>Tìm hiểu thêm <span>→</span></button></div>
        <button className="nav-link" onClick={() => setPage('settings')}><Settings size={19}/><span>Cài đặt</span></button>
        <div className="profile"><div className="avatar">AD</div><div className="profile-info"><b>Administrator</b><small>Quản trị viên</small></div><MoreHorizontal size={19}/></div>
      </div>
    </aside>
    {mobileNav && <div className="mobile-shade" onClick={() => setMobileNav(false)} />}
    <main className="main-area">
      <header className="topbar">
        <button className="mobile-menu icon-btn" onClick={() => setMobileNav(true)}><Menu/></button>
        <div className="breadcrumb">Thư viện <span>/</span> <b>{currentTitle}</b></div>
        <div className="top-actions"><div className="today"><CalendarDays size={16}/> Thứ Năm, 17/12/2026</div><button className="icon-btn notification" title="Thông báo"><Bell size={19}/><i/></button><div className="top-avatar">AD</div></div>
      </header>
      <div className="page-content">
        {page === 'dashboard' && <Dashboard books={books} setPage={setPage}/>}
        {page === 'books' && <BooksPage books={filteredBooks} total={books.length} search={search} setSearch={setSearch} filter={filter} setFilter={setFilter} onAdd={openAdd} onEdit={openEdit} onDelete={deleteBook}/>}
        {page === 'readers' && <ReadersPage/>}
        {page === 'loans' && <LoansPage/>}
        {page === 'settings' && <SettingsPage/>}
        <footer className="footer">© 2026 Libra Library Manager <span>Được thiết kế để quản lý thư viện đơn giản hơn.</span></footer>
      </div>
    </main>
    {modal === 'book' && <Modal title={editing ? 'Chỉnh sửa thông tin sách' : 'Thêm sách mới'} onClose={() => setModal(null)}>
      <form className="book-form" onSubmit={submitBook}>
        <label>ISBN <input required value={form.isbn} disabled={!!editing} placeholder="Ví dụ: 9780132350884" onChange={e => setForm({...form, isbn:e.target.value})}/></label>
        <label>Tên sách <input required value={form.title} placeholder="Nhập tên sách" onChange={e => setForm({...form, title:e.target.value})}/></label>
        <div className="form-row"><label>Tác giả <input required value={form.author} placeholder="Tên tác giả" onChange={e => setForm({...form, author:e.target.value})}/></label><label>Năm xuất bản <input required type="number" min="1000" max="2100" value={form.publishYear} onChange={e => setForm({...form, publishYear:Number(e.target.value)})}/></label></div>
        <label>Nhà xuất bản <input value={form.publisher} placeholder="Nhà xuất bản" onChange={e => setForm({...form, publisher:e.target.value})}/></label>
        <label className="check-label"><input type="checkbox" checked={form.available} onChange={e => setForm({...form, available:e.target.checked})}/> Sách hiện đang có sẵn</label>
        <div className="modal-actions"><button type="button" className="btn btn-light" onClick={() => setModal(null)}>Hủy</button><button className="btn btn-primary" type="submit">{editing ? 'Lưu thay đổi' : 'Thêm sách'}</button></div>
      </form>
    </Modal>}
    {notice && <div className="toast"><CheckCircle2 size={18}/>{notice}</div>}
  </div>
}

function PageHeading({ eyebrow, title, desc, action }) {
  return <div className="page-heading"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{desc}</p></div>{action}</div>
}
function Dashboard({ books, setPage }) {
  const available = books.filter(b => b.available).length
  const stats = [
    { label: 'Tổng đầu sách', value: books.length.toLocaleString('vi-VN'), note: 'Trong danh mục hiện tại', icon: BookMarked, tone: 'blue', trend: '+8.2%' },
    { label: 'Sách có sẵn', value: available.toLocaleString('vi-VN'), note: 'Sẵn sàng cho mượn', icon: CheckCircle2, tone: 'green', trend: 'Đang cập nhật' },
    { label: 'Đang được mượn', value: (books.length - available).toLocaleString('vi-VN'), note: 'Theo dữ liệu mẫu', icon: ArrowLeftRight, tone: 'orange', trend: 'Theo dõi' },
    { label: 'Độc giả', value: '128', note: 'Tổng số độc giả', icon: Users, tone: 'purple', trend: '+12 tháng này' },
  ]
  return <>
    <PageHeading eyebrow="TỔNG QUAN" title="Chào mừng trở lại!" desc="Đây là tình hình hoạt động thư viện của bạn hôm nay." action={<button className="btn btn-light"><CalendarDays size={16}/> Tháng 12, 2026 <ChevronDown size={15}/></button>}/>
    <div className="stats-grid">{stats.map((s,i)=><div className="stat-card" key={s.label}><div className="stat-top"><span>{s.label}</span><div className={`stat-icon ${s.tone}`}><s.icon size={19}/></div></div><strong>{s.value}</strong><div className="stat-bottom"><span>{s.note}</span><small className={i===0?'positive':''}>{s.trend}</small></div></div>)}</div>
    <div className="dashboard-grid">
      <section className="panel activity-panel"><div className="panel-heading"><div><h3>Hoạt động mượn sách</h3><p>Tổng quan lượt mượn trong 7 ngày gần đây</p></div><button className="select-small">7 ngày qua <ChevronDown size={14}/></button></div>
        <div className="chart-legend"><span><i className="legend-blue"/> Lượt mượn</span><span><i className="legend-light"/> Lượt trả</span></div>
        <div className="chart"><div className="y-labels"><span>40</span><span>30</span><span>20</span><span>10</span><span>0</span></div><div className="chart-main"><div className="grid-lines"><i/><i/><i/><i/><i/></div><div className="bars">{[['T2',55,30],['T3',75,45],['T4',48,35],['T5',88,56],['T6',65,42],['T7',95,62],['CN',70,48]].map(([d,a,b])=><div className="bar-group" key={d}><div className="bar-pair"><i style={{height:`${a}%`}}/><i style={{height:`${b}%`}}/></div><small>{d}</small></div>)}</div></div></div>
      </section>
      <section className="panel quick-panel"><div className="panel-heading"><div><h3>Thao tác nhanh</h3><p>Truy cập các chức năng thường dùng</p></div></div><div className="quick-list"><button onClick={()=>setPage('books')}><div className="quick-icon blue"><Plus size={19}/></div><span><b>Thêm sách mới</b><small>Cập nhật đầu sách vào kho</small></span><span className="quick-arrow">→</span></button><button onClick={()=>setPage('readers')}><div className="quick-icon purple"><Users size={19}/></div><span><b>Thêm độc giả</b><small>Quản lý thành viên thư viện</small></span><span className="quick-arrow">→</span></button><button onClick={()=>setPage('loans')}><div className="quick-icon orange"><ArrowLeftRight size={19}/></div><span><b>Tạo phiếu mượn</b><small>Ghi nhận lượt mượn sách</small></span><span className="quick-arrow">→</span></button></div></section>
    </div>
    <section className="panel recent-panel"><div className="panel-heading"><div><h3>Sách mới cập nhật</h3><p>Danh sách một số đầu sách trong thư viện</p></div><button className="text-btn" onClick={()=>setPage('books')}>Xem tất cả <span>→</span></button></div><div className="table-wrap"><table><thead><tr><th>TÊN SÁCH</th><th>ISBN</th><th>TÁC GIẢ</th><th>NĂM XB</th><th>TRẠNG THÁI</th></tr></thead><tbody>{books.slice(0,4).map(b=><tr key={b.isbn}><td><div className="book-cell"><div className="book-cover">{b.title.slice(0,1)}</div><b>{b.title}</b></div></td><td className="muted-cell">{b.isbn}</td><td>{b.author}</td><td>{b.publishYear}</td><td><Status value={b.available}/></td></tr>)}</tbody></table></div></section>
  </>
}
function BooksPage({ books, total, search, setSearch, filter, setFilter, onAdd, onEdit, onDelete }) {
  return <>
    <PageHeading eyebrow="DANH MỤC" title="Quản lý sách" desc="Quản lý, theo dõi và cập nhật danh mục sách của thư viện." action={<button className="btn btn-primary" onClick={onAdd}><Plus size={17}/> Thêm sách mới</button>}/>
    <div className="book-summary"><div><span>Tổng số đầu sách</span><b>{total}</b></div><div><span>Đang hiển thị</span><b>{books.length}</b></div><div><span>Có sẵn</span><b>{books.filter(b=>b.available).length}</b></div></div>
    <section className="panel books-panel"><div className="toolbar"><div className="search-box"><Search size={17}/><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Tìm theo tên sách, ISBN, tác giả..."/>{search && <button onClick={()=>setSearch('')}><X size={15}/></button>}</div><div className="toolbar-right"><div className="filter-select"><Filter size={16}/><select value={filter} onChange={e=>setFilter(e.target.value)}><option value="all">Tất cả trạng thái</option><option value="available">Có sẵn</option><option value="borrowed">Đang mượn</option></select></div><button className="btn btn-light export-btn" onClick={()=>{const csv=['ISBN,Tên sách,Tác giả,NXB,Năm xuất bản,Trạng thái',...books.map(b=>[b.isbn,`"${b.title}"`,`"${b.author}"`,`"${b.publisher}"`,b.publishYear,b.available?'Có sẵn':'Đang mượn'].join(','))].join('\n');const a=document.createElement('a');a.href=URL.createObjectURL(new Blob(['\ufeff'+csv],{type:'text/csv;charset=utf-8;'}));a.download='danh-sach-sach.csv';a.click();URL.revokeObjectURL(a.href)}}><Download size={16}/> Xuất file</button></div></div>
      <div className="table-wrap"><table><thead><tr><th>THÔNG TIN SÁCH</th><th>ISBN</th><th>NHÀ XUẤT BẢN</th><th>NĂM XB</th><th>TRẠNG THÁI</th><th className="actions-col">THAO TÁC</th></tr></thead><tbody>{books.map((b,i)=><tr key={b.isbn}><td><div className="book-cell"><div className={`book-cover cover-${i%5}`}>{b.title.slice(0,1)}</div><div><b>{b.title}</b><small>{b.author}</small></div></div></td><td className="muted-cell">{b.isbn}</td><td>{b.publisher || '—'}</td><td>{b.publishYear}</td><td><Status value={b.available}/></td><td><div className="row-actions"><button className="icon-btn" title="Chỉnh sửa" onClick={()=>onEdit(b)}><Pencil size={16}/></button><button className="icon-btn danger-hover" title="Xóa" onClick={()=>onDelete(b.isbn)}><Trash2 size={16}/></button></div></td></tr>)}</tbody></table>
      {books.length===0 && <div className="empty-state"><Search size={28}/><b>Không tìm thấy sách</b><p>Thử thay đổi từ khóa hoặc bộ lọc của bạn.</p></div>}</div>
      <div className="table-footer"><span>Hiển thị <b>{books.length}</b> trên tổng số <b>{total}</b> đầu sách</span><span>Dữ liệu bản thử nghiệm</span></div>
    </section>
  </>
}
function ReadersPage() {
  const [q,setQ]=useState('')
  const rows=sampleReaders.filter(r=>(r.name+r.email+r.id).toLowerCase().includes(q.toLowerCase()))
  return <><PageHeading eyebrow="THÀNH VIÊN" title="Quản lý độc giả" desc="Theo dõi thông tin và trạng thái thành viên thư viện." action={<button className="btn btn-primary" onClick={()=>alert('Chức năng thêm độc giả sẽ kết nối với API ở bước backend.')}><Plus size={17}/> Thêm độc giả</button>}/><section className="panel books-panel"><div className="toolbar"><div className="search-box"><Search size={17}/><input value={q} onChange={e=>setQ(e.target.value)} placeholder="Tìm tên, email hoặc mã độc giả..."/></div><span className="result-count">{rows.length} độc giả</span></div><div className="table-wrap"><table><thead><tr><th>MÃ ĐỘC GIẢ</th><th>HỌ VÀ TÊN</th><th>EMAIL</th><th>SỐ ĐIỆN THOẠI</th><th>NGÀY THAM GIA</th><th>TRẠNG THÁI</th></tr></thead><tbody>{rows.map(r=><tr key={r.id}><td className="muted-cell">{r.id}</td><td><b>{r.name}</b></td><td>{r.email}</td><td>{r.phone}</td><td>{r.joined}</td><td><Status value={r.status}/></td></tr>)}</tbody></table></div></section><div className="info-note"><AlertCircle size={17}/> Đây là dữ liệu minh họa. Chức năng thêm, sửa, xóa độc giả sẽ được kết nối khi backend có API tương ứng.</div></>
}
function LoansPage() {
  return <><PageHeading eyebrow="GIAO DỊCH" title="Mượn & trả sách" desc="Theo dõi các phiếu mượn, hạn trả và tình trạng sách." action={<button className="btn btn-primary" onClick={()=>alert('Chức năng tạo phiếu mượn sẽ được kết nối với API ở bước backend.')}><Plus size={17}/> Tạo phiếu mượn</button>}/><div className="loan-stats"><div><Clock3/><span>Đang mượn</span><b>18</b></div><div><AlertCircle/><span>Quá hạn</span><b>3</b></div><div><CheckCircle2/><span>Đã trả tháng này</span><b>42</b></div></div><section className="panel books-panel"><div className="toolbar"><div><h3>Danh sách phiếu mượn</h3><p className="subline">Các giao dịch gần đây trong thư viện</p></div><button className="btn btn-light"><Filter size={16}/> Bộ lọc</button></div><div className="table-wrap"><table><thead><tr><th>MÃ PHIẾU</th><th>ĐỘC GIẢ</th><th>TÊN SÁCH</th><th>NGÀY MƯỢN</th><th>HẠN TRẢ</th><th>TRẠNG THÁI</th></tr></thead><tbody>{sampleLoans.map(l=><tr key={l.id}><td className="muted-cell">{l.id}</td><td><b>{l.reader}</b></td><td>{l.book}</td><td>{l.borrow}</td><td>{l.due}</td><td><Status value={l.status}/></td></tr>)}</tbody></table></div></section><div className="info-note"><AlertCircle size={17}/> Dữ liệu phiếu mượn hiện là dữ liệu minh họa, chưa lấy từ MySQL.</div></>
}
function SettingsPage() {
  return <><PageHeading eyebrow="HỆ THỐNG" title="Cài đặt" desc="Thông tin và cấu hình giao diện quản lý thư viện."/><section className="panel settings-card"><div className="settings-logo"><LibraryBig size={26}/></div><h3>Libra Library Manager</h3><p>Giao diện quản lý thư viện được xây dựng bằng React + Vite.</p><div className="settings-line"><span>Phiên bản giao diện</span><b>1.0.0</b></div><div className="settings-line"><span>Backend dự kiến</span><b>Spring Boot REST API</b></div><div className="settings-line"><span>Database</span><b>MySQL</b></div><div className="settings-line"><span>Chế độ dữ liệu</span><b><Status value="Active"/></b></div></section></>
}
