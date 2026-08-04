import {
    FileCode2,
    Globe,
    FolderOpen,
    Database
} from "lucide-react";

import "./QuickActions.css";

const actions = [
    {
        icon: <FileCode2 size={30} />,
        title: "Import Spec",
        description: "Upload YAML or JSON OpenAPI files"
    },
    {
        icon: <Globe size={30} />,
        title: "Import URL",
        description: "Import an OpenAPI specification from URL"
    },
    {
        icon: <FolderOpen size={30} />,
        title: "Collections",
        description: "Browse saved API collections"
    },
    {
        icon: <Database size={30} />,
        title: "Environments",
        description: "Manage variables and secrets"
    }
];

function QuickActions() {

    return (

        <section className="quick-actions">

            <h2>Quick Actions</h2>

            <div className="action-grid">

                {actions.map(action => (

                    <div
                        key={action.title}
                        className="action-card"
                    >

                        <div className="action-icon">
                            {action.icon}
                        </div>

                        <h3>{action.title}</h3>

                        <p>{action.description}</p>

                    </div>

                ))}

            </div>

        </section>

    );

}

export default QuickActions;