export function SpecialisationList({ items, selectedId, loading, onSelect }) {
  return (
    <section className="catalogue-panel">
      <div className="panel-header"><div><span className="eyebrow">PROGRAM AREAS</span><h2>All specialisations</h2></div><span className="count-badge">{items.length}</span></div>
      {loading && items.length === 0 ? <div className="list-empty">Loading catalogue...</div> : items.length === 0 ? (
        <div className="list-empty"><span className="empty-symbol">◈</span><b>No specialisations yet</b><p>An administrator can add the first one.</p></div>
      ) : (
        <div className="specialisation-items">
          {items.map((item) => (
            <button key={item.id} className={`specialisation-item ${item.id === selectedId ? 'selected' : ''}`} onClick={() => onSelect(item)}>
              <span className="item-mark">{item.code.slice(0, 2)}</span>
              <span className="item-copy"><b>{item.name}</b><small>{item.year} year · {item.courses.length} course{item.courses.length === 1 ? '' : 's'}</small></span>
              <span className="item-arrow">›</span>
            </button>
          ))}
        </div>
      )}
    </section>
  );
}
