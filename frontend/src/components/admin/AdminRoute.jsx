import { useEffect, useState } from "react";
import { Navigate } from "react-router";

const API_URL = "http://localhost:8080/api";

function AdminRoute({ children }) {
    const [status, setStatus] = useState("loading");

    useEffect(() => {
        let isMounted = true;

        async function checkAdmin() {
            try {
                const response = await fetch(`${API_URL}/auth/me`, {
                    credentials: "include",
                });

                if (!response.ok) {
                    if (isMounted) {
                        setStatus("unauthenticated");
                    }
                    return;
                }

                const data = await response.json();

                if (isMounted) {
                    setStatus(data.role === "ADMIN" ? "authorized" : "forbidden");
                }
            } catch (error) {
                console.error("Nie udało się sprawdzić uprawnień:", error);

                if (isMounted) {
                    setStatus("error");
                }
            }
        }

        checkAdmin();

        return () => {
            isMounted = false;
        };
    }, []);

    if (status === "loading") {
        return (
            <div className="min-h-screen bg-[#181818] flex items-center justify-center text-gray-300">
                Sprawdzanie uprawnień...
            </div>
        );
    }

    if (status === "unauthenticated") {
        return <Navigate to="/login" replace />;
    }

    if (status === "forbidden") {
        return <Navigate to="/" replace />;
    }

    if (status === "error") {
        return (
            <div className="min-h-screen bg-[#181818] flex items-center justify-center text-white">
                <p>Nie udało się zweryfikować uprawnień. Spróbuj ponownie.</p>
            </div>
        );
    }

    return children;
}

export default AdminRoute;
