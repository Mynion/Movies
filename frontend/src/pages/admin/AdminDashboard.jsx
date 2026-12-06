import { Link } from "react-router";

function AdminDashboard() {
    const sections = [
        {
            title: "Zgłoszenia",
            description: "Przeglądaj i rozpatruj zgłoszenia użytkowników.",
            path: "/admin/reports",
        },
        {
            title: "Recenzje",
            description: "Zarządzaj publicznymi recenzjami i komentarzami.",
            path: "/admin/reviews",
        },
        {
            title: "Użytkownicy",
            description: "Przeglądaj konta i zarządzaj blokadami.",
            path: "/admin/users",
        },
    ];

    return (
        <div>
            <h2 className="text-3xl font-bold mb-2">
                Panel administratora
            </h2>

            <p className="text-gray-400 mb-8">
                Zarządzaj zgłoszeniami, recenzjami i użytkownikami MovieDiary.
            </p>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
                {sections.map((section) => (
                    <Link
                        key={section.path}
                        to={section.path}
                        className="bg-[#242426] border border-[#303034] rounded-xl p-6 hover:border-[#cf6054] transition"
                    >
                        <h3 className="text-xl font-semibold mb-2">
                            {section.title}
                        </h3>

                        <p className="text-gray-400 text-sm">
                            {section.description}
                        </p>

                        <span className="inline-block mt-5 text-sm text-[#cf6054]">
                            Otwórz sekcję →
                        </span>
                    </Link>
                ))}
            </div>
        </div>
    );
}

export default AdminDashboard;
