
import { NavLink, Outlet, useNavigate } from "react-router";

function AdminLayout() {
    const navigate = useNavigate();

    const navItems = [
        { to: "/admin", label: "Dashboard", end: true },
        { to: "/admin/reports", label: "Zgłoszenia" },
        { to: "/admin/reviews", label: "Recenzje" },
        { to: "/admin/users", label: "Użytkownicy" },
    ];

    return (
        <div className="min-h-screen bg-[#181818] text-white">
            <header className="bg-[#242426] border-b border-[#303034]">
                <div className="max-w-7xl mx-auto px-6 py-4 flex flex-wrap items-center justify-between gap-4">
                    <div>
                        <h1 className="text-xl font-bold">MovieDiary</h1>
                        <p className="text-xs text-gray-400">
                            Panel administratora
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={() => navigate("/")}
                        className="text-sm text-gray-300 hover:text-white transition"
                    >
                        Wróć do strony głównej
                    </button>
                </div>
            </header>

            <div className="max-w-7xl mx-auto px-6 py-8 grid grid-cols-1 md:grid-cols-[220px_1fr] gap-8">
                <aside className="bg-[#242426] border border-[#303034] rounded-xl p-4 h-fit">
                    <p className="text-xs uppercase tracking-wider text-gray-500 font-semibold px-3 mb-3">
                        Zarządzanie
                    </p>

                    <nav className="flex flex-col gap-1">
                        {navItems.map((item) => (
                            <NavLink
                                key={item.to}
                                to={item.to}
                                end={item.end}
                                className={({ isActive }) =>
                                    `px-3 py-2.5 rounded-lg text-sm transition ${
                                        isActive
                                            ? "bg-[#cf6054] text-white"
                                            : "text-gray-300 hover:bg-[#303034] hover:text-white"
                                    }`
                                }
                            >
                                {item.label}
                            </NavLink>
                        ))}
                    </nav>
                </aside>

                <main className="min-w-0">
                    <Outlet />
                </main>
            </div>
        </div>
    );
}

export default AdminLayout;
