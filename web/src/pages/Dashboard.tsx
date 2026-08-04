import DashboardHero from "../components/dashboard/DashboardHero";
import QuickActions from "../components/dashboard/QuickActions";

import "./Dashboard.css";

function Dashboard() {

    return (

        <div className="dashboard">

            <DashboardHero />

            <QuickActions />

        </div>

    );

}

export default Dashboard;