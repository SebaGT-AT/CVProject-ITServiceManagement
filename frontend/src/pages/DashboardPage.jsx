import StatusCard from "../components/StatusCard";

const cards = [
  {
    title: "Foundation",
    value: "Stage 1",
    description: "Project skeleton ready for domain modules and enterprise workflows."
  },
  {
    title: "Backend",
    value: "Spring Boot",
    description: "Initial API, validation strategy and security baseline created."
  },
  {
    title: "Frontend",
    value: "React + Vite",
    description: "UI foundation prepared for dashboards, tickets and admin panels."
  }
];

function DashboardPage() {
  return (
    <main className="dashboard-shell">
      <section className="hero-panel container py-5">
        <div className="row align-items-center g-4">
          <div className="col-lg-7">
            <span className="eyebrow">IT Service Management</span>
            <h1 className="display-4 fw-bold mt-3">Professional help desk platform foundation</h1>
            <p className="lead text-secondary mt-3">
              This first stage establishes the architecture, project structure and delivery pipeline
              for a portfolio-ready ITSM product.
            </p>
          </div>
          <div className="col-lg-5">
            <div className="blueprint-card p-4">
              <p className="small text-uppercase fw-semibold mb-2">Next delivery focus</p>
              <h2 className="h4 fw-bold">Authentication, roles and ticket core</h2>
              <p className="mb-0 text-secondary">
                The platform is now ready to implement identity, permissions and the first business entities.
              </p>
            </div>
          </div>
        </div>
        <div className="row g-4 mt-4">
          {cards.map((card) => (
            <div className="col-md-4" key={card.title}>
              <StatusCard {...card} />
            </div>
          ))}
        </div>
      </section>
    </main>
  );
}

export default DashboardPage;
