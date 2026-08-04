import { NavLink } from "react-router-dom";

import {
  LayoutDashboard,
  FileCode2,
  FolderOpen,
  Globe,
  History,
  ShieldCheck,
  Activity,
  Bot,
  Settings,
} from "lucide-react";

import { CodeXml } from "lucide-react";

import "./Sidebar.css";
type SidebarProps = {
  collapsed: boolean;
};

function Sidebar({
  collapsed,
}: SidebarProps) {
  return (
    <aside
      className={`sidebar ${
        collapsed ? "collapsed" : ""
      }`}
    >
      <div className="sidebar-logo">
          <CodeXml size={28}/>
          {!collapsed && <span>API Explorer</span>}
      </div>

      <div className="sidebar-section">

        {!collapsed && (
          <p className="sidebar-title">
            WORKSPACE
          </p>
        )}

        <NavLink to="/dashboard">
            <LayoutDashboard size={20} />
            {!collapsed && <span>Dashboard</span>}
        </NavLink>

        <NavLink to="/workbench">
            <FileCode2 size={20} />
            {!collapsed && <span>API Workbench</span>}
        </NavLink>

        <NavLink to="/collections">
            <FolderOpen size={20} />
            {!collapsed && <span>Collections</span>}
        </NavLink>

        <NavLink to="/environments">
            <Globe size={20} />
            {!collapsed && <span>Environments</span>}
        </NavLink>

        <NavLink to="/history">
            <History size={20} />
            {!collapsed && <span>History</span>}
        </NavLink>

      </div>

      <div className="sidebar-section">

        {!collapsed && (
          <p className="sidebar-title">
            QUALITY
          </p>
        )}

        <NavLink to="/validation">
            <ShieldCheck size={20} />
            {!collapsed && <span>Contract Validation</span>}
        </NavLink>

        <NavLink to="/health">
            <Activity size={20} />
            {!collapsed && <span>API Health</span>}
        </NavLink>

      </div>

      <div className="sidebar-section">

        {!collapsed && (
          <p className="sidebar-title">
            AI
          </p>
        )}

        <NavLink to="/ai">
            <Bot size={20} />
            {!collapsed && <span>AI Assistant</span>}
        </NavLink>

      </div>

      <div className="sidebar-section">

        {!collapsed && (
          <p className="sidebar-title">
            SETTINGS
          </p>
        )}

       <NavLink to="/settings">
           <Settings size={20} />
           {!collapsed && <span>Settings</span>}
       </NavLink>

      </div>

    </aside>
  );
}

export default Sidebar;