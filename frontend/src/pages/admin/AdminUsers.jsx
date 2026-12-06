import { useCallback, useEffect, useState } from "react";

const API_URL = "http://localhost:8080/api";

function AdminUsers() {
    const [users, setUsers] = useState([]);
    const [selectedUser, setSelectedUser] = useState(null);
    const [bans, setBans] = useState([]);

    const [query, setQuery] = useState("");
    const [role, setRole] = useState("");
    const [loading, setLoading] = useState(true);
    const [detailsLoading, setDetailsLoading] = useState(false);
    const [bansLoading, setBansLoading] = useState(false);

    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    const [banReason, setBanReason] = useState("");
    const [temporaryBan, setTemporaryBan] = useState(false);
    const [expiresAt, setExpiresAt] = useState("");

    const [banLoading, setBanLoading] = useState(false);
    const [unbanLoading, setUnbanLoading] = useState(false);

    const loadUsers = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const params = new URLSearchParams();

            if (query.trim()) {
                params.set("query", query.trim());
            }

            if (role) {
                params.set("role", role);
            }

            const response = await fetch(
                `${API_URL}/admin/users?${params.toString()}`,
                { credentials: "include" }
            );

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Sesja wygasła. Zaloguj się ponownie.");
                }

                if (response.status === 403) {
                    throw new Error("Nie masz uprawnień administratora.");
                }

                throw new Error("Nie udało się pobrać użytkowników.");
            }

            const data = await response.json();
            setUsers(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [query, role]);

    useEffect(() => {
        loadUsers();
    }, [loadUsers]);

    const loadUserDetails = async (user) => {
        setSelectedUser(user);
        setBans([]);
        setNotice("");
        setError("");
        setDetailsLoading(true);
        setBansLoading(true);

        try {
            const [userResponse, bansResponse] = await Promise.all([
                fetch(`${API_URL}/admin/users/${user.id}`, {
                    credentials: "include",
                }),
                fetch(`${API_URL}/admin/users/${user.id}/bans`, {
                    credentials: "include",
                }),
            ]);

            if (!userResponse.ok) {
                throw new Error("Nie udało się pobrać danych użytkownika.");
            }

            if (!bansResponse.ok) {
                throw new Error("Nie udało się pobrać historii blokad.");
            }

            const [userData, bansData] = await Promise.all([
                userResponse.json(),
                bansResponse.json(),
            ]);

            setSelectedUser(userData);
            setBans(bansData);
        } catch (err) {
            setError(err.message);
        } finally {
            setDetailsLoading(false);
            setBansLoading(false);
        }
    };

    const handleBan = async (event) => {
        event.preventDefault();

        if (!selectedUser) return;

        if (!banReason.trim()) {
            setError("Podaj powód blokady.");
            return;
        }

        if (temporaryBan && !expiresAt) {
            setError("Wybierz datę zakończenia blokady.");
            return;
        }

        const expiration = temporaryBan
            ? new Date(expiresAt).toISOString()
            : null;

        if (expiration && new Date(expiration) <= new Date()) {
            setError("Data zakończenia blokady musi być w przyszłości.");
            return;
        }

        setBanLoading(true);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/admin/users/${selectedUser.id}/ban`,
                {
                    method: "POST",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        reason: banReason.trim(),
                        expiresAt: expiration,
                    }),
                }
            );

            if (!response.ok) {
                const data = await response.json().catch(() => null);

                if (response.status === 403) {
                    throw new Error("Nie można zablokować konta administratora.");
                }

                if (response.status === 409) {
                    throw new Error("Użytkownik ma już aktywną blokadę.");
                }

                if (response.status === 400) {
                    throw new Error(data?.message || "Nieprawidłowe dane blokady.");
                }

                throw new Error(data?.message || "Nie udało się zablokować użytkownika.");
            }

            setBanReason("");
            setTemporaryBan(false);
            setExpiresAt("");

            setNotice("Użytkownik został zablokowany.");

            await loadUserDetails(selectedUser);
            await loadUsers();
        } catch (err) {
            setError(err.message);
        } finally {
            setBanLoading(false);
        }
    };

    const handleUnban = async () => {
        if (!selectedUser) return;

        const confirmed = window.confirm(
            `Czy na pewno chcesz odblokować użytkownika ${selectedUser.username}?`
        );

        if (!confirmed) return;

        setUnbanLoading(true);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/admin/users/${selectedUser.id}/ban`,
                {
                    method: "DELETE",
                    credentials: "include",
                }
            );

            if (!response.ok) {
                if (response.status === 409) {
                    throw new Error("Użytkownik nie ma aktywnej blokady.");
                }

                throw new Error("Nie udało się odblokować użytkownika.");
            }

            setNotice("Użytkownik został odblokowany.");

            await loadUserDetails(selectedUser);
            await loadUsers();
        } catch (err) {
            setError(err.message);
        } finally {
            setUnbanLoading(false);
        }
    };

    const formatDate = (date) => {
        if (!date) return "Brak danych";

        return new Date(date).toLocaleString("pl-PL");
    };

    const getBanStatus = (ban) => {
        if (ban.active && !ban.expiresAt) {
            return "Aktywna – bezterminowa";
        }

        if (ban.active && ban.expiresAt) {
            return "Aktywna – czasowa";
        }

        if (!ban.active && ban.revokedAt) {
            return "Cofnięta";
        }

        return "Wygasła";
    };

    return (
        <div>
            <div className="mb-8">
                <h1 className="text-3xl font-bold mb-2">
                    Zarządzanie użytkownikami
                </h1>

                <p className="text-gray-400">
                    Przeglądaj konta, zarządzaj blokadami i sprawdzaj historię.
                </p>
            </div>

            {notice && (
                <div className="bg-green-900/30 border border-green-700 text-green-300 rounded-lg p-4 mb-5">
                    {notice}
                </div>
            )}

            {error && (
                <div className="bg-red-900/30 border border-red-700 text-red-300 rounded-lg p-4 mb-5">
                    {error}
                </div>
            )}

            <div className="flex flex-col sm:flex-row gap-3 mb-6">
                <input
                    type="text"
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                    placeholder="Szukaj użytkownika lub e-maila..."
                    className="flex-1 bg-[#242426] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                />

                <select
                    value={role}
                    onChange={(e) => setRole(e.target.value)}
                    className="bg-[#242426] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                >
                    <option value="">Wszystkie role</option>
                    <option value="USER">Użytkownicy</option>
                    <option value="ADMIN">Administratorzy</option>
                </select>
            </div>

            <p className="text-sm text-gray-500 mb-4">
                Liczba użytkowników: {users.length}
            </p>

            <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
                {/* Lista użytkowników */}
                <section>
                    <h2 className="text-xl font-semibold mb-4">
                        Użytkownicy
                    </h2>

                    <div className="space-y-3">
                        {loading ? (
                            <p className="text-gray-400">
                                Ładowanie użytkowników...
                            </p>
                        ) : users.length === 0 ? (
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6 text-gray-400">
                                Nie znaleziono użytkowników.
                            </div>
                        ) : (
                            users.map((user) => (
                                <button
                                    key={user.id}
                                    type="button"
                                    onClick={() => loadUserDetails(user)}
                                    className={`w-full text-left bg-[#242426] border rounded-xl p-5 transition ${
                                        selectedUser?.id === user.id
                                            ? "border-[#cf6054]"
                                            : "border-[#303034] hover:border-[#55555c]"
                                    }`}
                                >
                                    <div className="flex items-center justify-between gap-3">
                                        <div>
                                            <h3 className="font-semibold">
                                                {user.username}
                                            </h3>

                                            <p className="text-sm text-gray-400 mt-1">
                                                {user.email}
                                            </p>
                                        </div>

                                        <div className="flex flex-col items-end gap-2">
                                            <span className="text-xs px-2 py-1 rounded-full bg-[#303034] text-gray-300">
                                                {user.role}
                                            </span>

                                            {user.banned && (
                                                <span className="text-xs px-2 py-1 rounded-full bg-red-900/40 text-red-300">
                                                    Zablokowany
                                                </span>
                                            )}
                                        </div>
                                    </div>

                                    <p className="text-xs text-gray-500 mt-3">
                                        Utworzono: {formatDate(user.createdAt)}
                                    </p>
                                </button>
                            ))
                        )}
                    </div>
                </section>

                {/* Szczegóły użytkownika */}
                <section>
                    <h2 className="text-xl font-semibold mb-4">
                        Szczegóły użytkownika
                    </h2>

                    {!selectedUser ? (
                        <div className="bg-[#242426] border border-[#303034] rounded-xl p-8 text-center">
                            <p className="text-gray-400">
                                Wybierz użytkownika z listy.
                            </p>
                        </div>
                    ) : detailsLoading ? (
                        <div className="bg-[#242426] border border-[#303034] rounded-xl p-8">
                            <p className="text-gray-400">
                                Ładowanie szczegółów...
                            </p>
                        </div>
                    ) : (
                        <div className="space-y-5">
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6">
                                <h3 className="text-xl font-bold mb-4">
                                    {selectedUser.username}
                                </h3>

                                <div className="space-y-3 text-sm">
                                    <div>
                                        <p className="text-gray-500">ID</p>
                                        <p>{selectedUser.id}</p>
                                    </div>

                                    <div>
                                        <p className="text-gray-500">E-mail</p>
                                        <p>{selectedUser.email}</p>
                                    </div>

                                    <div>
                                        <p className="text-gray-500">Rola</p>
                                        <p>{selectedUser.role}</p>
                                    </div>

                                    <div>
                                        <p className="text-gray-500">Data rejestracji</p>
                                        <p>{formatDate(selectedUser.createdAt)}</p>
                                    </div>

                                    <div>
                                        <p className="text-gray-500">Status konta</p>
                                        <p className={selectedUser.banned ? "text-red-400" : "text-green-400"}>
                                            {selectedUser.banned ? "Zablokowane" : "Aktywne"}
                                        </p>
                                    </div>
                                </div>

                                {selectedUser.banned ? (
                                    <button
                                        type="button"
                                        onClick={handleUnban}
                                        disabled={unbanLoading}
                                        className="mt-6 bg-green-700 hover:bg-green-600 disabled:opacity-50 text-white px-5 py-2.5 rounded-lg text-sm transition"
                                    >
                                        {unbanLoading ? "Odblokowywanie..." : "Odblokuj użytkownika"}
                                    </button>
                                ) : selectedUser.role === "USER" ? (
                                    <form
                                        onSubmit={handleBan}
                                        className="mt-6 pt-5 border-t border-[#303034] space-y-4"
                                    >
                                        <h4 className="font-semibold">
                                            Zablokuj użytkownika
                                        </h4>

                                        <div>
                                            <label className="block text-sm text-gray-400 mb-2">
                                                Powód blokady
                                            </label>

                                            <textarea
                                                value={banReason}
                                                onChange={(e) => setBanReason(e.target.value)}
                                                rows={3}
                                                required
                                                placeholder="Podaj powód blokady..."
                                                className="w-full bg-[#181818] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054] resize-y"
                                            />
                                        </div>

                                        <label className="flex items-center gap-3 text-sm text-gray-300">
                                            <input
                                                type="checkbox"
                                                checked={temporaryBan}
                                                onChange={(e) => setTemporaryBan(e.target.checked)}
                                                className="accent-[#cf6054]"
                                            />
                                            Blokada tymczasowa
                                        </label>

                                        {temporaryBan && (
                                            <div>
                                                <label className="block text-sm text-gray-400 mb-2">
                                                    Koniec blokady
                                                </label>

                                                <input
                                                    type="datetime-local"
                                                    value={expiresAt}
                                                    onChange={(e) => setExpiresAt(e.target.value)}
                                                    required
                                                    className="w-full bg-[#181818] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                                                />
                                            </div>
                                        )}

                                        <button
                                            type="submit"
                                            disabled={banLoading}
                                            className="bg-[#cf6054] hover:bg-[#b94d43] disabled:opacity-50 text-white px-5 py-2.5 rounded-lg text-sm transition"
                                        >
                                            {banLoading ? "Blokowanie..." : "Zablokuj użytkownika"}
                                        </button>
                                    </form>
                                ) : null}
                            </div>

                            {/* Historia blokad */}
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6">
                                <h3 className="text-lg font-semibold mb-4">
                                    Historia blokad
                                </h3>

                                {bansLoading ? (
                                    <p className="text-gray-400">
                                        Ładowanie historii...
                                    </p>
                                ) : bans.length === 0 ? (
                                    <p className="text-gray-400">
                                        Brak historii blokad.
                                    </p>
                                ) : (
                                    <div className="space-y-3">
                                        {bans.map((ban) => (
                                            <div
                                                key={ban.id}
                                                className="bg-[#181818] border border-[#303034] rounded-lg p-4"
                                            >
                                                <div className="flex items-center justify-between gap-3 mb-2">
                                                    <span className={`text-xs px-2 py-1 rounded-full ${
                                                        ban.active
                                                            ? "bg-red-900/40 text-red-300"
                                                            : "bg-[#303034] text-gray-300"
                                                    }`}>
                                                        {getBanStatus(ban)}
                                                    </span>

                                                    <span className="text-xs text-gray-500">
                                                        ID: {ban.id}
                                                    </span>
                                                </div>

                                                <p className="text-sm text-gray-300 mb-3">
                                                    {ban.reason}
                                                </p>

                                                <div className="text-xs text-gray-500 space-y-1">
                                                    <p>
                                                        Administrator: {ban.adminUsername || "Nieznany"}
                                                    </p>

                                                    <p>
                                                        Początek: {formatDate(ban.createdAt)}
                                                    </p>

                                                    <p>
                                                        Koniec: {ban.expiresAt
                                                        ? formatDate(ban.expiresAt)
                                                        : "Bezterminowo"}
                                                    </p>

                                                    {ban.revokedAt && (
                                                        <p>
                                                            Cofnięto: {formatDate(ban.revokedAt)}
                                                        </p>
                                                    )}
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </div>
                    )}
                </section>
            </div>
        </div>
    );
}

export default AdminUsers;
