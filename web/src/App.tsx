import {
  BrowserRouter,
  Routes,
  Route,
} from "react-router-dom";

import LandingPage from "./pages/LandingPage";
import Dashboard from "./pages/Dashboard";
import ApiWorkbenchPage from "./pages/ApiWorkbenchPage";
import CollectionsPage from "./pages/CollectionsPage";
import HistoryPage from "./pages/HistoryPage";
import EnvironmentPage from "./pages/EnvironmentPage";
import ContractValidationPage from "./pages/ContractValidationPage";
import HealthPage from "./pages/HealthPage";
import AiAssistantPage from "./pages/AiAssistantPage";
import SettingsPage from "./pages/SettingsPage";

import Layout from "./layout/Layout";

function App() {
  return (
    <BrowserRouter>
      <Routes>

        <Route
          path="/"
          element={<LandingPage />}
        />

        <Route element={<Layout />}>

          <Route
            path="/dashboard"
            element={<Dashboard />}
          />

          <Route
            path="/workbench"
            element={<ApiWorkbenchPage />}
          />

          <Route
            path="/collections"
            element={<CollectionsPage />}
          />

          <Route
            path="/history"
            element={<HistoryPage />}
          />

          <Route
            path="/environments"
            element={<EnvironmentPage />}
          />

          <Route
            path="/validation"
            element={<ContractValidationPage />}
          />

          <Route
            path="/health"
            element={<HealthPage />}
          />

          <Route
            path="/ai"
            element={<AiAssistantPage />}
          />

          <Route
            path="/settings"
            element={<SettingsPage />}
          />

        </Route>

      </Routes>
    </BrowserRouter>
  );
}

export default App;