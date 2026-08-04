import { useState } from "react";
import { Outlet } from "react-router-dom";

import Sidebar from "./Sidebar";
import Navbar from "./Navbar";

import "./Layout.css";

function Layout() {

  const [collapsed, setCollapsed] = useState(false);

  return (

    <div className="layout">

      <Sidebar collapsed={collapsed} />

      <div className="layout-content">

        <Navbar
          collapsed={collapsed}
          setCollapsed={setCollapsed}
        />

        <main className="page-content">

          <Outlet />

        </main>

      </div>

    </div>

  );

}

export default Layout;