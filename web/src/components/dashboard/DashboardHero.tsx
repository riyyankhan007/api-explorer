import "./DashboardHero.css";

function DashboardHero() {

  const hour = new Date().getHours();

  let greeting = "Good Evening";

  if (hour < 12) {
    greeting = "Good Morning";
  } else if (hour < 18) {
    greeting = "Good Afternoon";
  }

  return (

    <section className="dashboard-hero">

      <div>

        <span className="dashboard-badge">
          🚀 Welcome Back
        </span>

        <h1>
          {greeting}
        </h1>

        <p>
          Ready to build, test and explore your APIs?
        </p>

      </div>

    </section>

  );

}

export default DashboardHero;