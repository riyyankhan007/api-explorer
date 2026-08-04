import "./Navbar.css";

type NavbarProps = {
  collapsed: boolean;
  setCollapsed: React.Dispatch<
    React.SetStateAction<boolean>
  >;
};

function Navbar({
  collapsed,
  setCollapsed,
}: NavbarProps) {

  return (

    <header className="navbar">

      <div className="navbar-left">

        <button
          className="collapse-button"
          onClick={() =>
            setCollapsed(!collapsed)
          }
        >
          ☰
        </button>

        <div>

          <h2>API Workbench</h2>

          <p>
            Modern OpenAPI Development Platform
          </p>

        </div>

      </div>

      <div className="navbar-right">

        <input
          className="navbar-search"
          placeholder="Search APIs..."
        />

        <button className="navbar-icon">
          🔔
        </button>

        <button className="navbar-icon">
          🌙
        </button>

        <div className="navbar-user">
          RK
        </div>

      </div>

    </header>

  );

}

export default Navbar;