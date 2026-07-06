function StatusCard({ title, value, description }) {
  return (
    <div className="card shadow-sm border-0 h-100">
      <div className="card-body">
        <p className="text-uppercase small fw-semibold text-secondary mb-2">{title}</p>
        <h3 className="fw-bold mb-2">{value}</h3>
        <p className="text-secondary mb-0">{description}</p>
      </div>
    </div>
  );
}

export default StatusCard;
