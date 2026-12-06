import { useCallback, useEffect, useState } from "react";

const API_URL = "http://localhost:8080/api";

function AdminReviews() {
    const [reviews, setReviews] = useState([]);
    const [selectedReview, setSelectedReview] = useState(null);
    const [comments, setComments] = useState([]);

    const [query, setQuery] = useState("");
    const [loading, setLoading] = useState(true);
    const [commentsLoading, setCommentsLoading] = useState(false);
    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    const [deletingReview, setDeletingReview] = useState(false);
    const [deletingCommentId, setDeletingCommentId] = useState(null);

    const loadReviews = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const params = new URLSearchParams();

            if (query.trim()) {
                params.set("query", query.trim());
            }

            const response = await fetch(
                `${API_URL}/admin/reviews?${params.toString()}`,
                {
                    credentials: "include",
                }
            );

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Sesja wygasła. Zaloguj się ponownie.");
                }

                if (response.status === 403) {
                    throw new Error("Nie masz uprawnień administratora.");
                }

                throw new Error("Nie udało się pobrać recenzji.");
            }

            const data = await response.json();
            setReviews(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [query]);

    useEffect(() => {
        loadReviews();
    }, [loadReviews]);

    const loadComments = async (reviewId) => {
        setCommentsLoading(true);
        setComments([]);
        setError("");

        try {
            const response = await fetch(
                `${API_URL}/reviews/${reviewId}/comments`,
                {
                    credentials: "include",
                }
            );

            if (!response.ok) {
                throw new Error("Nie udało się pobrać komentarzy.");
            }

            const data = await response.json();
            setComments(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setCommentsLoading(false);
        }
    };

    const handleSelectReview = (review) => {
        setSelectedReview(review);
        setNotice("");
        loadComments(review.id);
    };

    const handleDeleteReview = async () => {
        if (!selectedReview) return;

        const confirmed = window.confirm(
            `Czy na pewno chcesz usunąć recenzję "${selectedReview.title}"?\n\nUsunięte zostaną również jej komentarze, polubienia i zgłoszenia. Ocena filmu pozostanie bez zmian.`
        );

        if (!confirmed) return;

        setDeletingReview(true);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/admin/reviews/${selectedReview.id}`,
                {
                    method: "DELETE",
                    credentials: "include",
                }
            );

            if (!response.ok) {
                if (response.status === 404) {
                    throw new Error("Recenzja nie istnieje lub jest prywatna.");
                }

                throw new Error("Nie udało się usunąć recenzji.");
            }

            setReviews((prev) =>
                prev.filter((review) => review.id !== selectedReview.id)
            );

            setSelectedReview(null);
            setComments([]);
            setNotice("Recenzja została usunięta.");
        } catch (err) {
            setError(err.message);
        } finally {
            setDeletingReview(false);
        }
    };

    const handleDeleteComment = async (commentId) => {
        const confirmed = window.confirm(
            "Czy na pewno chcesz usunąć ten komentarz?"
        );

        if (!confirmed) return;

        setDeletingCommentId(commentId);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/admin/comments/${commentId}`,
                {
                    method: "DELETE",
                    credentials: "include",
                }
            );

            if (!response.ok) {
                if (response.status === 404) {
                    throw new Error("Komentarz nie istnieje.");
                }

                throw new Error("Nie udało się usunąć komentarza.");
            }

            setComments((prev) =>
                prev.filter((comment) => comment.id !== commentId)
            );

            setNotice("Komentarz został usunięty.");
        } catch (err) {
            setError(err.message);
        } finally {
            setDeletingCommentId(null);
        }
    };

    const formatDate = (date) => {
        if (!date) return "Brak daty";

        return new Date(date).toLocaleString("pl-PL");
    };

    return (
        <div>
            <div className="mb-8">
                <h1 className="text-3xl font-bold mb-2">
                    Zarządzanie recenzjami
                </h1>

                <p className="text-gray-400">
                    Przeglądaj i moderuj publiczne recenzje użytkowników.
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

            <div className="mb-6">
                <input
                    type="text"
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                    placeholder="Szukaj po tytule, treści lub użytkowniku..."
                    className="w-full bg-[#242426] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                />

                <p className="text-sm text-gray-500 mt-2">
                    Liczba recenzji: {reviews.length}
                </p>
            </div>

            <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
                {/* Lista recenzji */}
                <section>
                    <h2 className="text-xl font-semibold mb-4">
                        Recenzje
                    </h2>

                    <div className="space-y-3">
                        {loading ? (
                            <p className="text-gray-400">
                                Ładowanie recenzji...
                            </p>
                        ) : reviews.length === 0 ? (
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6 text-gray-400">
                                Nie znaleziono recenzji.
                            </div>
                        ) : (
                            reviews.map((review) => (
                                <button
                                    key={review.id}
                                    type="button"
                                    onClick={() => handleSelectReview(review)}
                                    className={`w-full text-left bg-[#242426] border rounded-xl p-5 transition ${
                                        selectedReview?.id === review.id
                                            ? "border-[#cf6054]"
                                            : "border-[#303034] hover:border-[#55555c]"
                                    }`}
                                >
                                    <div className="flex items-start justify-between gap-3 mb-2">
                                        <h3 className="font-semibold text-white">
                                            {review.title}
                                        </h3>

                                        <span className="text-xs px-2 py-1 rounded-full bg-[#303034] text-gray-300 shrink-0">
                                            {review.visibility === "PUBLIC"
                                                ? "Publiczna"
                                                : "Prywatna"}
                                        </span>
                                    </div>

                                    <p className="text-sm text-gray-400 mb-3">
                                        {review.username || "Użytkownik"} •{" "}
                                        {formatDate(review.createdAt)}
                                    </p>

                                    <p className="text-sm text-gray-300 line-clamp-3 whitespace-pre-wrap">
                                        {review.content}
                                    </p>

                                    <div className="flex flex-wrap gap-4 mt-4 text-xs text-gray-500">
                                        <span>
                                            {review.likesCount ?? 0} polubień
                                        </span>

                                        <span>
                                            {review.commentsCount ?? 0} komentarzy
                                        </span>

                                        <span>
                                            ID: {review.id}
                                        </span>
                                    </div>
                                </button>
                            ))
                        )}
                    </div>
                </section>

                {/* Szczegóły recenzji */}
                <section>
                    <h2 className="text-xl font-semibold mb-4">
                        Szczegóły recenzji
                    </h2>

                    {!selectedReview ? (
                        <div className="bg-[#242426] border border-[#303034] rounded-xl p-8 text-center">
                            <p className="text-gray-400">
                                Wybierz recenzję z listy, aby zobaczyć szczegóły.
                            </p>
                        </div>
                    ) : (
                        <div className="space-y-5">
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6">
                                <div className="flex items-start justify-between gap-4 mb-4">
                                    <div>
                                        <h3 className="text-xl font-bold mb-2">
                                            {selectedReview.title}
                                        </h3>

                                        <p className="text-sm text-gray-400">
                                            Autor: {selectedReview.username}
                                        </p>
                                    </div>

                                    <span className="text-xs px-3 py-1 rounded-full bg-[#303034] text-gray-300">
                                        {selectedReview.visibility === "PUBLIC"
                                            ? "Publiczna"
                                            : "Prywatna"}
                                    </span>
                                </div>

                                <div className="grid grid-cols-2 gap-3 text-sm mb-5">
                                    <div className="bg-[#181818] rounded-lg p-3">
                                        <p className="text-gray-500 mb-1">
                                            ID recenzji
                                        </p>
                                        <p>{selectedReview.id}</p>
                                    </div>

                                    <div className="bg-[#181818] rounded-lg p-3">
                                        <p className="text-gray-500 mb-1">
                                            ID użytkownika
                                        </p>
                                        <p>{selectedReview.userId}</p>
                                    </div>

                                    <div className="bg-[#181818] rounded-lg p-3">
                                        <p className="text-gray-500 mb-1">
                                            Polubienia
                                        </p>
                                        <p>{selectedReview.likesCount ?? 0}</p>
                                    </div>

                                    <div className="bg-[#181818] rounded-lg p-3">
                                        <p className="text-gray-500 mb-1">
                                            Komentarze
                                        </p>
                                        <p>{selectedReview.commentsCount ?? 0}</p>
                                    </div>
                                </div>

                                <p className="text-sm text-gray-500 mb-2">
                                    Data dodania: {formatDate(selectedReview.createdAt)}
                                </p>

                                <div className="border-t border-[#303034] pt-4 mt-4">
                                    <h4 className="font-semibold mb-2">
                                        Treść recenzji
                                    </h4>

                                    <p className="text-gray-300 whitespace-pre-wrap leading-relaxed">
                                        {selectedReview.content}
                                    </p>
                                </div>

                                <div className="mt-6 pt-5 border-t border-[#303034]">
                                    <button
                                        type="button"
                                        onClick={handleDeleteReview}
                                        disabled={deletingReview}
                                        className="bg-[#cf6054] hover:bg-[#b94d43] disabled:opacity-50 disabled:cursor-not-allowed text-white px-5 py-2.5 rounded-lg text-sm transition"
                                    >
                                        {deletingReview
                                            ? "Usuwanie..."
                                            : "Usuń recenzję"}
                                    </button>
                                </div>
                            </div>

                            {/* Komentarze */}
                            <div className="bg-[#242426] border border-[#303034] rounded-xl p-6">
                                <h3 className="text-lg font-semibold mb-4">
                                    Komentarze
                                </h3>

                                {commentsLoading ? (
                                    <p className="text-gray-400">
                                        Ładowanie komentarzy...
                                    </p>
                                ) : comments.length === 0 ? (
                                    <p className="text-gray-400">
                                        Brak komentarzy do tej recenzji.
                                    </p>
                                ) : (
                                    <div className="space-y-3">
                                        {comments.map((comment) => (
                                            <div
                                                key={comment.id}
                                                className="bg-[#181818] border border-[#303034] rounded-lg p-4"
                                            >
                                                <div className="flex items-start justify-between gap-3 mb-2">
                                                    <div>
                                                        <p className="font-medium">
                                                            {comment.username}
                                                        </p>

                                                        <p className="text-xs text-gray-500 mt-1">
                                                            {formatDate(comment.createdAt)}
                                                        </p>
                                                    </div>

                                                    <button
                                                        type="button"
                                                        onClick={() =>
                                                            handleDeleteComment(comment.id)
                                                        }
                                                        disabled={deletingCommentId === comment.id}
                                                        className="text-sm text-[#cf6054] hover:text-[#e8796e] disabled:opacity-50 transition shrink-0"
                                                    >
                                                        {deletingCommentId === comment.id
                                                            ? "Usuwanie..."
                                                            : "Usuń"}
                                                    </button>
                                                </div>

                                                <p className="text-sm text-gray-300 whitespace-pre-wrap">
                                                    {comment.content}
                                                </p>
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

export default AdminReviews;
