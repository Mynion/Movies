import { useCallback, useEffect, useState } from "react";

const API_URL = "http://localhost:8080/api";

const FILTERS = [
    { value: "ALL", label: "Wszystkie" },
    { value: "PENDING", label: "Oczekujące" },
    { value: "ACCEPTED", label: "Zaakceptowane" },
    { value: "REJECTED", label: "Odrzucone" },
];

function formatDate(value) {
    if (!value) return "Brak daty";

    return new Date(value).toLocaleString("pl-PL", {
        dateStyle: "medium",
        timeStyle: "short",
    });
}

function getStatusLabel(status) {
    switch (status) {
        case "PENDING":
            return "Oczekujące";
        case "ACCEPTED":
            return "Zaakceptowane";
        case "REJECTED":
            return "Odrzucone";
        default:
            return status || "Nieznany";
    }
}

function getStatusClass(status) {
    switch (status) {
        case "PENDING":
            return "bg-yellow-500/10 text-yellow-400 border-yellow-500/30";
        case "ACCEPTED":
            return "bg-green-500/10 text-green-400 border-green-500/30";
        case "REJECTED":
            return "bg-red-500/10 text-red-400 border-red-500/30";
        default:
            return "bg-[#303034] text-gray-300 border-[#414146]";
    }
}

function AdminReports() {
    const [reports, setReports] = useState([]);
    const [filter, setFilter] = useState("PENDING");
    const [selectedReport, setSelectedReport] = useState(null);

    const [loading, setLoading] = useState(true);
    const [detailsLoading, setDetailsLoading] = useState(false);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState("");
    const [detailsError, setDetailsError] = useState("");
    const [actionError, setActionError] = useState("");
    const [notice, setNotice] = useState("");

    const loadReports = useCallback(async () => {
        setLoading(true);
        setError("");
        setNotice("");

        try {
            const query = filter === "ALL"
                ? ""
                : `?status=${encodeURIComponent(filter)}`;

            const response = await fetch(
                `${API_URL}/admin/reports${query}`,
                { credentials: "include" }
            );

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Sesja wygasła. Zaloguj się ponownie.");
                }

                if (response.status === 403) {
                    throw new Error("Nie masz uprawnień do przeglądania zgłoszeń.");
                }

                throw new Error(`Nie udało się pobrać zgłoszeń (${response.status}).`);
            }

            const data = await response.json();
            setReports(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Wystąpił błąd podczas pobierania zgłoszeń.");
            setReports([]);
        } finally {
            setLoading(false);
        }
    }, [filter]);

    useEffect(() => {
        loadReports();
    }, [loadReports]);

    const openReport = async (id) => {
        setSelectedReport(null);
        setDetailsError("");
        setActionError("");
        setDetailsLoading(true);

        try {
            const response = await fetch(
                `${API_URL}/admin/reports/${id}`,
                { credentials: "include" }
            );

            if (!response.ok) {
                if (response.status === 404) {
                    throw new Error("Zgłoszenie nie istnieje.");
                }

                if (response.status === 401) {
                    throw new Error("Sesja wygasła. Zaloguj się ponownie.");
                }

                if (response.status === 403) {
                    throw new Error("Nie masz uprawnień do tego zgłoszenia.");
                }

                throw new Error(`Nie udało się pobrać szczegółów (${response.status}).`);
            }

            const data = await response.json();
            setSelectedReport(data);
        } catch (err) {
            setDetailsError(err.message || "Nie udało się pobrać szczegółów zgłoszenia.");
        } finally {
            setDetailsLoading(false);
        }
    };

    const updateReportStatus = async (status) => {
        if (!selectedReport || selectedReport.status !== "PENDING") {
            return;
        }

        const actionLabel = status === "ACCEPTED" ? "zaakceptować" : "odrzucić";

        if (!window.confirm(`Czy na pewno chcesz ${actionLabel} to zgłoszenie?`)) {
            return;
        }

        setSaving(true);
        setActionError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/admin/reports/${selectedReport.id}/status`,
                {
                    method: "PATCH",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({ status }),
                }
            );

            if (!response.ok) {
                let message = `Nie udało się zmienić statusu (${response.status}).`;

                if (response.status === 400) {
                    message = "Nieprawidłowy status zgłoszenia.";
                } else if (response.status === 404) {
                    message = "Zgłoszenie nie istnieje.";
                } else if (response.status === 409) {
                    message = "To zgłoszenie zostało już wcześniej rozpatrzone.";
                } else if (response.status === 401) {
                    message = "Sesja wygasła. Zaloguj się ponownie.";
                } else if (response.status === 403) {
                    message = "Nie masz uprawnień do rozpatrywania zgłoszeń.";
                }

                throw new Error(message);
            }

            const updatedReport = await response.json();

            setSelectedReport(updatedReport);

            await loadReports();

            setNotice(
                status === "ACCEPTED"
                    ? "Zgłoszenie zostało zaakceptowane."
                    : "Zgłoszenie zostało odrzucone."
            );

            setNotice(
                status === "ACCEPTED"
                    ? "Zgłoszenie zostało zaakceptowane."
                    : "Zgłoszenie zostało odrzucone."
            );
        } catch (err) {
            setActionError(err.message || "Nie udało się rozpatrzyć zgłoszenia.");
        } finally {
            setSaving(false);
        }
    };

    return (
        <div>
            <div className="flex flex-wrap items-start justify-between gap-4 mb-7">
                <div>
                    <h2 className="text-3xl font-bold mb-2">
                        Zgłoszenia
                    </h2>
                    <p className="text-gray-400 text-sm">
                        Przeglądaj i rozpatruj zgłoszenia dotyczące recenzji.
                    </p>
                </div>

                <button
                    onClick={loadReports}
                    disabled={loading}
                    className="bg-[#303034] hover:bg-[#414146] disabled:opacity-50 px-4 py-2 rounded-lg text-sm transition"
                >
                    Odśwież
                </button>
            </div>

            <div className="flex flex-wrap gap-2 mb-6">
                {FILTERS.map((item) => (
                    <button
                        key={item.value}
                        onClick={() => setFilter(item.value)}
                        className={`px-4 py-2 rounded-lg text-sm border transition ${
                            filter === item.value
                                ? "bg-[#cf6054] border-[#cf6054] text-white"
                                : "bg-[#242426] border-[#303034] text-gray-300 hover:border-[#cf6054]"
                        }`}
                    >
                        {item.label}
                    </button>
                ))}
            </div>

            {error && (
                <div className="bg-red-500/10 border border-red-500/30 text-red-300 rounded-lg p-4 mb-5">
                    {error}
                </div>
            )}

            {notice && (
                <div className="bg-green-500/10 border border-green-500/30 text-green-300 rounded-lg p-4 mb-5">
                    {notice}
                </div>
            )}

            <div className="grid grid-cols-1 xl:grid-cols-[minmax(0,1fr)_minmax(320px,0.9fr)] gap-5 items-start">
                <section className="bg-[#242426] border border-[#303034] rounded-xl overflow-hidden">
                    <div className="px-5 py-4 border-b border-[#303034] flex justify-between items-center">
                        <h3 className="font-semibold">Lista zgłoszeń</h3>
                        <span className="text-xs text-gray-500">
                            {reports.length} wyników
                        </span>
                    </div>

                    {loading ? (
                        <p className="p-6 text-gray-400 text-sm">
                            Ładowanie zgłoszeń...
                        </p>
                    ) : reports.length === 0 ? (
                        <p className="p-6 text-gray-400 text-sm">
                            Brak zgłoszeń dla wybranego filtra.
                        </p>
                    ) : (
                        <div className="divide-y divide-[#303034]">
                            {reports.map((report) => (
                                <button
                                    key={report.id}
                                    onClick={() => openReport(report.id)}
                                    className={`w-full text-left p-5 hover:bg-[#303034]/60 transition ${
                                        selectedReport?.id === report.id
                                            ? "bg-[#303034]/60"
                                            : ""
                                    }`}
                                >
                                    <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
                                        <span className="font-semibold text-white">
                                            Zgłoszenie #{report.id}
                                        </span>

                                        <span className={`text-xs border rounded-full px-2.5 py-1 ${getStatusClass(report.status)}`}>
                                            {getStatusLabel(report.status)}
                                        </span>
                                    </div>

                                    <p className="text-sm text-gray-300 mb-2 line-clamp-2">
                                        {report.content}
                                    </p>

                                    <div className="flex flex-wrap justify-between gap-2 text-xs text-gray-500">
                                        <span>
                                            Zgłaszający: {report.username}
                                        </span>
                                        <span>
                                            {formatDate(report.createdAt)}
                                        </span>
                                    </div>

                                    <p className="text-xs text-gray-500 mt-2">
                                        Recenzja: {report.reviewTitle || "Bez tytułu"}
                                    </p>
                                </button>
                            ))}
                        </div>
                    )}
                </section>

                <section className="bg-[#242426] border border-[#303034] rounded-xl p-5 min-w-0">
                    <h3 className="font-semibold text-lg mb-4">
                        Szczegóły zgłoszenia
                    </h3>

                    {detailsLoading ? (
                        <p className="text-gray-400 text-sm">
                            Ładowanie szczegółów...
                        </p>
                    ) : detailsError ? (
                        <p className="text-red-300 text-sm">
                            {detailsError}
                        </p>
                    ) : !selectedReport ? (
                        <p className="text-gray-400 text-sm">
                            Wybierz zgłoszenie z listy, aby zobaczyć szczegóły.
                        </p>
                    ) : (
                        <div>
                            <div className="flex flex-wrap justify-between gap-2 mb-5">
                                <span className="font-semibold">
                                    Zgłoszenie #{selectedReport.id}
                                </span>

                                <span className={`text-xs border rounded-full px-2.5 py-1 h-fit ${getStatusClass(selectedReport.status)}`}>
                                    {getStatusLabel(selectedReport.status)}
                                </span>
                            </div>

                            <div className="space-y-4 text-sm">
                                <div>
                                    <p className="text-gray-500 mb-1">Powód zgłoszenia</p>
                                    <p className="text-gray-200 whitespace-pre-wrap">
                                        {selectedReport.content}
                                    </p>
                                </div>

                                <div>
                                    <p className="text-gray-500 mb-1">Zgłaszający</p>
                                    <p>{selectedReport.username} (ID: {selectedReport.userId})</p>
                                </div>

                                <div>
                                    <p className="text-gray-500 mb-1">Data zgłoszenia</p>
                                    <p>{formatDate(selectedReport.createdAt)}</p>
                                </div>

                                <div className="border-t border-[#303034] pt-4">
                                    <p className="text-gray-500 mb-1">Tytuł recenzji</p>
                                    <p className="font-semibold">
                                        {selectedReport.reviewTitle || "Bez tytułu"}
                                    </p>

                                    <p className="text-gray-500 mt-3 mb-1">Treść recenzji</p>
                                    <p className="text-gray-300 whitespace-pre-wrap break-words">
                                        {selectedReport.reviewContent || "Brak treści"}
                                    </p>
                                </div>

                                <div>
                                    <p className="text-gray-500 mb-1">Autor recenzji</p>
                                    <p>
                                        {selectedReport.reviewAuthorUsername || "Nieznany"}
                                        {selectedReport.reviewAuthorId != null &&
                                            ` (ID: ${selectedReport.reviewAuthorId})`}
                                    </p>
                                </div>

                                <div>
                                    <p className="text-gray-500 mb-1">Produkcja</p>
                                    <p>
                                        {selectedReport.mediaTitle || "Nieznana"}
                                    </p>
                                    <p className="text-xs text-gray-500">
                                        ID pozycji: {selectedReport.mediaItemId ?? "—"}
                                    </p>
                                </div>
                            </div>

                            {actionError && (
                                <div className="mt-5 bg-red-500/10 border border-red-500/30 text-red-300 rounded-lg p-3 text-sm">
                                    {actionError}
                                </div>
                            )}

                            {selectedReport.status === "PENDING" ? (
                                <div className="flex flex-wrap gap-3 mt-6">
                                    <button
                                        onClick={() => updateReportStatus("ACCEPTED")}
                                        disabled={saving}
                                        className="flex-1 bg-green-700 hover:bg-green-600 disabled:opacity-50 px-4 py-2.5 rounded-lg text-sm font-medium transition"
                                    >
                                        {saving ? "Zapisywanie..." : "Zaakceptuj"}
                                    </button>

                                    <button
                                        onClick={() => updateReportStatus("REJECTED")}
                                        disabled={saving}
                                        className="flex-1 bg-red-700 hover:bg-red-600 disabled:opacity-50 px-4 py-2.5 rounded-lg text-sm font-medium transition"
                                    >
                                        {saving ? "Zapisywanie..." : "Odrzuć"}
                                    </button>
                                </div>
                            ) : (
                                <p className="mt-6 text-sm text-gray-500">
                                    To zgłoszenie zostało już rozpatrzone.
                                </p>
                            )}
                        </div>
                    )}
                </section>
            </div>
        </div>
    );
}

export default AdminReports;
