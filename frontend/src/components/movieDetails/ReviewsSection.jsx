
import { useEffect, useState } from "react";

const API_URL = "http://localhost:8080/api";

function ReviewsSection({
                            reviews,
                            userReview,
                            openReviewModal,
                            currentUser,
                        }) {
    const [reviewData, setReviewData] = useState({});
    const [comments, setComments] = useState({});
    const [expandedReview, setExpandedReview] = useState(null);

    const [commentInputs, setCommentInputs] = useState({});
    const [editingComment, setEditingComment] = useState(null);
    const [editingContent, setEditingContent] = useState("");

    const [reportReview, setReportReview] = useState(null);
    const [reportContent, setReportContent] = useState("");
    const [reportLoading, setReportLoading] = useState(false);

    const [loadingComments, setLoadingComments] = useState(null);
    const [commentLoading, setCommentLoading] = useState(false);
    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    const [authUser, setAuthUser] = useState(currentUser || null);

    const allReviews = [
        ...reviews.filter((item) => item.id !== userReview?.id),
        ...(userReview ? [userReview] : []),
    ].sort(
        (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
    );

    useEffect(() => {
        let cancelled = false;

        const loadLikes = async () => {
            const publicReviews = allReviews.filter(
                (review) => review.visibility === "PUBLIC"
            );

            const results = await Promise.all(
                publicReviews.map(async (review) => {
                    try {
                        const response = await fetch(
                            `${API_URL}/reviews/${review.id}/likes`,
                            { credentials: "include" }
                        );

                        if (!response.ok) return null;

                        return {
                            id: review.id,
                            data: await response.json(),
                        };
                    } catch {
                        return null;
                    }
                })
            );

            if (cancelled) return;

            setReviewData((prev) => {
                const updated = { ...prev };

                results.forEach((result) => {
                    if (result) {
                        updated[result.id] = {
                            ...updated[result.id],
                            ...result.data,
                        };
                    }
                });

                return updated;
            });
        };

        loadLikes();

        return () => {
            cancelled = true;
        };
    }, [reviews, userReview]);

    useEffect(() => {
        fetch(`${API_URL}/auth/me`, {
            credentials: "include",
        })
            .then((response) => {
                if (!response.ok) {
                    setAuthUser(null);
                    return null;
                }

                return response.json();
            })
            .then((data) => {
                if (data) {
                    setAuthUser(data);
                }
            })
            .catch(() => setAuthUser(null));
    }, []);

    const activeUser = currentUser || authUser;
    const isLoggedIn = Boolean(activeUser);

    const handleLike = async (review) => {
        if (!isLoggedIn) {
            setError("Zaloguj się, aby polubić recenzję.");
            return;
        }

        const current = reviewData[review.id] || {
            likesCount: review.likesCount || 0,
            likedByCurrentUser: review.likedByCurrentUser || false,
        };

        const method = current.likedByCurrentUser ? "DELETE" : "PUT";

        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/reviews/${review.id}/like`,
                {
                    method,
                    credentials: "include",
                }
            );

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Zaloguj się ponownie.");
                }

                throw new Error("Nie udało się zmienić polubienia.");
            }

            const data = await response.json();

            setReviewData((prev) => ({
                ...prev,
                [review.id]: {
                    ...prev[review.id],
                    ...data,
                },
            }));
        } catch (err) {
            setError(err.message);
        }
    };

    const loadComments = async (reviewId) => {
        setLoadingComments(reviewId);
        setError("");

        try {
            const response = await fetch(
                `${API_URL}/reviews/${reviewId}/comments`,
                { credentials: "include" }
            );

            if (!response.ok) {
                throw new Error("Nie udało się pobrać komentarzy.");
            }

            const data = await response.json();

            setComments((prev) => ({
                ...prev,
                [reviewId]: data,
            }));
        } catch (err) {
            setError(err.message);
        } finally {
            setLoadingComments(null);
        }
    };

    const toggleComments = async (review) => {
        if (expandedReview === review.id) {
            setExpandedReview(null);
            return;
        }

        setExpandedReview(review.id);

        if (!comments[review.id]) {
            await loadComments(review.id);
        }
    };

    const handleAddComment = async (reviewId) => {
        const content = commentInputs[reviewId]?.trim();

        if (!content) {
            setError("Komentarz nie może być pusty.");
            return;
        }

        if (content.length > 2000) {
            setError("Komentarz może mieć maksymalnie 2000 znaków.");
            return;
        }

        if (!isLoggedIn) {
            setError("Zaloguj się, aby dodać komentarz.");
            return;
        }

        setCommentLoading(true);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/reviews/${reviewId}/comments`,
                {
                    method: "POST",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({ content }),
                }
            );

            if (!response.ok) {
                throw new Error("Nie udało się dodać komentarza.");
            }

            const newComment = await response.json();

            setComments((prev) => ({
                ...prev,
                [reviewId]: [...(prev[reviewId] || []), newComment],
            }));

            setCommentInputs((prev) => ({
                ...prev,
                [reviewId]: "",
            }));

            setNotice("Komentarz został dodany.");
        } catch (err) {
            setError(err.message);
        } finally {
            setCommentLoading(false);
        }
    };

    const handleEditComment = async (commentId, reviewId) => {
        const content = editingContent.trim();

        if (!content || content.length > 2000) {
            setError("Komentarz musi mieć od 1 do 2000 znaków.");
            return;
        }

        try {
            const response = await fetch(
                `${API_URL}/comments/${commentId}`,
                {
                    method: "PUT",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({ content }),
                }
            );

            if (!response.ok) {
                throw new Error("Nie udało się edytować komentarza.");
            }

            const updatedComment = await response.json();

            setComments((prev) => ({
                ...prev,
                [reviewId]: prev[reviewId].map((comment) =>
                    comment.id === commentId ? updatedComment : comment
                ),
            }));

            setEditingComment(null);
            setEditingContent("");
            setNotice("Komentarz został zaktualizowany.");
            setError("");
        } catch (err) {
            setError(err.message);
        }
    };

    const handleDeleteComment = async (commentId, reviewId) => {
        if (!window.confirm("Czy na pewno chcesz usunąć komentarz?")) {
            return;
        }

        try {
            const response = await fetch(
                `${API_URL}/comments/${commentId}`,
                {
                    method: "DELETE",
                    credentials: "include",
                }
            );

            if (!response.ok) {
                throw new Error("Nie udało się usunąć komentarza.");
            }

            setComments((prev) => ({
                ...prev,
                [reviewId]: prev[reviewId].filter(
                    (comment) => comment.id !== commentId
                ),
            }));

            setNotice("Komentarz został usunięty.");
            setError("");
        } catch (err) {
            setError(err.message);
        }
    };

    const handleReport = async (event) => {
        event.preventDefault();

        if (!reportReview) return;

        const content = reportContent.trim();

        if (!content) {
            setError("Podaj powód zgłoszenia.");
            return;
        }

        if (content.length > 1000) {
            setError("Powód zgłoszenia może mieć maksymalnie 1000 znaków.");
            return;
        }

        setReportLoading(true);
        setError("");
        setNotice("");

        try {
            const response = await fetch(
                `${API_URL}/reviews/${reportReview.id}/report`,
                {
                    method: "POST",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({ content }),
                }
            );

            const data = await response.json().catch(() => null);

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Zaloguj się, aby zgłosić recenzję.");
                }

                if (response.status === 403) {
                    throw new Error("Nie możesz zgłosić własnej recenzji.");
                }

                if (response.status === 409) {
                    throw new Error(
                        data?.message || "Ta recenzja została już przez Ciebie zgłoszona."
                    );
                }

                throw new Error(
                    data?.message || "Nie udało się wysłać zgłoszenia."
                );
            }

            setReportReview(null);
            setReportContent("");
            setNotice("Zgłoszenie zostało wysłane do administratora.");
        } catch (err) {
            setError(err.message);
        } finally {
            setReportLoading(false);
        }
    };

    const formatDate = (date) => {
        if (!date) return "";

        return new Date(date).toLocaleDateString("pl-PL");
    };

    return (
        <>
            <section className="max-w-7xl mx-auto px-6 pb-16">
                <h2 className="text-2xl font-bold mb-4">
                    Recenzje użytkowników
                </h2>

                {error && (
                    <div className="bg-red-900/30 border border-red-700 text-red-300 rounded-lg p-3 mb-4">
                        {error}
                    </div>
                )}

                {notice && (
                    <div className="bg-green-900/30 border border-green-700 text-green-300 rounded-lg p-3 mb-4">
                        {notice}
                    </div>
                )}

                <div className="space-y-4">
                    {allReviews.map((item) => {
                        const isOwnReview =
                            activeUser?.username === item.username ||
                            userReview?.id === item.id;

                        const likes = reviewData[item.id] || {
                            likesCount: item.likesCount || 0,
                            likedByCurrentUser:
                                item.likedByCurrentUser || false,
                        };

                        const reviewComments = comments[item.id] || [];

                        return (
                            <article
                                key={item.id}
                                className="bg-[#242426] border border-[#303034] rounded-xl p-6"
                            >
                                <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-3 mb-3">
                                    <div>
                                        <h3 className="text-lg font-semibold">
                                            {item.title}
                                        </h3>

                                        <p className="text-sm text-gray-400 mt-1">
                                            {item.username || "Użytkownik"}
                                            {item.createdAt
                                                ? ` • ${formatDate(item.createdAt)}`
                                                : ""}
                                        </p>
                                    </div>

                                    <div className="flex items-center gap-3">
                                        <span className={`text-xs px-3 py-1 rounded-full ${
                                            item.visibility === "PRIVATE"
                                                ? "bg-[#414146] text-gray-300"
                                                : "bg-[#303034] text-gray-300"
                                        }`}>
                                            {item.visibility === "PRIVATE"
                                                ? "Prywatna"
                                                : "Publiczna"}
                                        </span>

                                        {isOwnReview && (
                                            <button
                                                type="button"
                                                onClick={openReviewModal}
                                                className="text-[#cf6054] hover:text-[#e8796e] text-sm transition"
                                            >
                                                Edytuj
                                            </button>
                                        )}
                                    </div>
                                </div>

                                <p className="text-gray-300 leading-relaxed whitespace-pre-wrap">
                                    {item.content}
                                </p>

                                {item.visibility === "PUBLIC" && (
                                    <div className="flex flex-wrap items-center gap-4 mt-5 pt-4 border-t border-[#303034]">
                                        <button
                                            type="button"
                                            onClick={() => handleLike(item)}
                                            className={`text-sm transition ${
                                                likes.likedByCurrentUser
                                                    ? "text-[#e8796e]"
                                                    : "text-gray-400 hover:text-white"
                                            }`}
                                        >
                                            {likes.likedByCurrentUser
                                                ? "♥ Lubię to"
                                                : "♡ Lubię to"}
                                            {" "}({likes.likesCount})
                                        </button>

                                        <button
                                            type="button"
                                            onClick={() => toggleComments(item)}
                                            className="text-sm text-gray-400 hover:text-white transition"
                                        >
                                            Komentarze ({item.commentsCount ?? reviewComments.length})
                                        </button>

                                        {!isOwnReview && (
                                            <button
                                                type="button"
                                                onClick={() => {
                                                    setReportReview(item);
                                                    setReportContent("");
                                                    setError("");
                                                    setNotice("");
                                                }}
                                                className="text-sm text-gray-400 hover:text-[#e8796e] transition ml-auto"
                                            >
                                                Zgłoś
                                            </button>
                                        )}
                                    </div>
                                )}

                                {expandedReview === item.id && (
                                    <div className="mt-5 border-t border-[#303034] pt-5">
                                        <h4 className="font-semibold mb-4">
                                            Komentarze
                                        </h4>

                                        {loadingComments === item.id ? (
                                            <p className="text-gray-400 text-sm">
                                                Ładowanie komentarzy...
                                            </p>
                                        ) : reviewComments.length === 0 ? (
                                            <p className="text-gray-400 text-sm mb-4">
                                                Brak komentarzy. Bądź pierwszy!
                                            </p>
                                        ) : (
                                            <div className="space-y-3 mb-5">
                                                {reviewComments.map((comment) => {
                                                    const isOwnComment =
                                                        activeUser?.username === comment.username;

                                                    return (
                                                        <div
                                                            key={comment.id}
                                                            className="bg-[#181818] border border-[#303034] rounded-lg p-4"
                                                        >
                                                            <div className="flex justify-between gap-3 mb-2">
                                                                <div>
                                                                    <p className="text-sm font-semibold">
                                                                        {comment.username}
                                                                    </p>

                                                                    <p className="text-xs text-gray-500 mt-1">
                                                                        {formatDate(comment.createdAt)}
                                                                    </p>
                                                                </div>

                                                                {isOwnComment && (
                                                                    <div className="flex gap-3 text-xs">
                                                                        <button
                                                                            type="button"
                                                                            onClick={() => {
                                                                                setEditingComment(comment.id);
                                                                                setEditingContent(comment.content);
                                                                            }}
                                                                            className="text-[#cf6054] hover:text-[#e8796e]"
                                                                        >
                                                                            Edytuj
                                                                        </button>

                                                                        <button
                                                                            type="button"
                                                                            onClick={() => handleDeleteComment(comment.id, item.id)}
                                                                            className="text-red-400 hover:text-red-300"
                                                                        >
                                                                            Usuń
                                                                        </button>
                                                                    </div>
                                                                )}
                                                            </div>

                                                            {editingComment === comment.id ? (
                                                                <div className="space-y-2">
                                                                    <textarea
                                                                        value={editingContent}
                                                                        onChange={(e) => setEditingContent(e.target.value)}
                                                                        maxLength={2000}
                                                                        rows={3}
                                                                        className="w-full bg-[#242426] border border-[#414146] rounded-lg px-3 py-2 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                                                                    />

                                                                    <div className="flex gap-3">
                                                                        <button
                                                                            type="button"
                                                                            onClick={() => handleEditComment(comment.id, item.id)}
                                                                            className="text-sm text-[#cf6054] hover:text-[#e8796e]"
                                                                        >
                                                                            Zapisz
                                                                        </button>

                                                                        <button
                                                                            type="button"
                                                                            onClick={() => setEditingComment(null)}
                                                                            className="text-sm text-gray-400 hover:text-white"
                                                                        >
                                                                            Anuluj
                                                                        </button>
                                                                    </div>
                                                                </div>
                                                            ) : (
                                                                <p className="text-sm text-gray-300 whitespace-pre-wrap">
                                                                    {comment.content}
                                                                </p>
                                                            )}
                                                        </div>
                                                    );
                                                })}
                                            </div>
                                        )}

                                        {isLoggedIn ? (
                                            <div className="space-y-2">
                                                <textarea
                                                    value={commentInputs[item.id] || ""}
                                                    onChange={(e) =>
                                                        setCommentInputs((prev) => ({
                                                            ...prev,
                                                            [item.id]: e.target.value,
                                                        }))
                                                    }
                                                    maxLength={2000}
                                                    rows={3}
                                                    placeholder="Napisz komentarz..."
                                                    className="w-full bg-[#181818] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054]"
                                                />

                                                <div className="flex justify-between items-center">
                                                    <span className="text-xs text-gray-500">
                                                        {(commentInputs[item.id] || "").length}/2000
                                                    </span>

                                                    <button
                                                        type="button"
                                                        onClick={() => handleAddComment(item.id)}
                                                        disabled={commentLoading}
                                                        className="bg-[#cf6054] hover:bg-[#b94d43] disabled:opacity-50 text-white px-4 py-2 rounded-lg text-sm transition"
                                                    >
                                                        {commentLoading
                                                            ? "Wysyłanie..."
                                                            : "Dodaj komentarz"}
                                                    </button>
                                                </div>
                                            </div>
                                        ) : (
                                            <p className="text-sm text-gray-400">
                                                Zaloguj się, aby dodać komentarz.
                                            </p>
                                        )}
                                    </div>
                                )}
                            </article>
                        );
                    })}

                    {allReviews.length === 0 && (
                        <div className="bg-[#242426] border border-[#303034] rounded-xl p-6">
                            <p className="text-gray-400">
                                Nie dodano jeszcze recenzji tej produkcji.
                            </p>
                        </div>
                    )}
                </div>
            </section>

            {/* Modal zgłoszenia */}
            {reportReview && (
                <div className="fixed inset-0 z-50 bg-black/70 flex items-center justify-center p-4">
                    <div className="w-full max-w-lg bg-[#242426] border border-[#414146] rounded-xl p-6">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold">
                                Zgłoś recenzję
                            </h3>

                            <button
                                type="button"
                                onClick={() => setReportReview(null)}
                                className="text-gray-400 hover:text-white text-xl"
                            >
                                ×
                            </button>
                        </div>

                        <p className="text-sm text-gray-400 mb-4">
                            Zgłaszasz recenzję: {reportReview.title}
                        </p>

                        <form onSubmit={handleReport}>
                            <label className="block text-sm text-gray-300 mb-2">
                                Powód zgłoszenia
                            </label>

                            <textarea
                                value={reportContent}
                                onChange={(e) => setReportContent(e.target.value)}
                                maxLength={1000}
                                required
                                rows={5}
                                placeholder="Opisz, dlaczego ta recenzja powinna zostać sprawdzona..."
                                className="w-full bg-[#181818] border border-[#414146] rounded-lg px-4 py-3 text-white outline-none focus:ring-1 focus:ring-[#cf6054] resize-y"
                            />

                            <div className="text-xs text-gray-500 text-right mt-1 mb-5">
                                {reportContent.length}/1000
                            </div>

                            <div className="flex justify-end gap-3">
                                <button
                                    type="button"
                                    onClick={() => setReportReview(null)}
                                    className="px-4 py-2 text-sm text-gray-300 hover:text-white"
                                >
                                    Anuluj
                                </button>

                                <button
                                    type="submit"
                                    disabled={reportLoading}
                                    className="bg-[#cf6054] hover:bg-[#b94d43] disabled:opacity-50 text-white px-5 py-2 rounded-lg text-sm transition"
                                >
                                    {reportLoading
                                        ? "Wysyłanie..."
                                        : "Wyślij zgłoszenie"}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </>
    );
}

export default ReviewsSection;
