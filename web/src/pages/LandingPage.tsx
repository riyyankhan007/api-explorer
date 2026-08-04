import { Link } from "react-router-dom";
import "./LandingPage.css";

function LandingPage() {

  return (

    <main className="landing-page">

      <nav className="landing-navbar">

        <h2>API Explorer</h2>

        <Link
          className="launch-button"
          to="/workbench"
        >
          Launch Workbench
        </Link>

      </nav>

      <section className="hero">

        <p className="hero-tag">
          Modern API Development Platform
        </p>

        <h1>
          Build, Explore and Test APIs
          <br />
          Faster than Ever.
        </h1>

        <p className="hero-description">

          Parse OpenAPI specifications, test endpoints,
          validate contracts, monitor API health and
          generate AI powered documentation — all in one place.

        </p>

        <Link
          className="hero-button"
          to="/workbench"
        >
          Launch API Explorer
        </Link>

      </section>

    </main>

  );

}

export default LandingPage;