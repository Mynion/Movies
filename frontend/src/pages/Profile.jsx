
import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate } from "react-router";
import Navbar from "../components/Navbar";

const API_URL = "http://localhost:8080/api";
const IMAGE_URL = "https://image.tmdb.org/t/p/";

const SCORE_LABELS = {
    STORY_SCORE: "Fabuła",
    ACTING_SCORE: "Aktorstwo",
    SOUNDTRACK_SCORE: "Ścieżka dźwiękowa",
    OVERALL_SCORE: "Ocena ogólna",
    CUSTOM_SCORE: "Własne kryterium"
};

function getMediaLabel(mediaType) {
    switch (mediaType) {
        case "MOVIE":
            return "Film";
        case "TV_SERIES":
            return "Serial";
        case "SEASON":
            return "Sezon";
        case "EPISODE":
            return "Odcinek";
        default:
            return "Produkcja";
    }
}

function getProductionKey(item) {
    return [
        item.tmdbId,
        item.mediaType,
        item.seasonNumber ?? "",
        item.episodeNumber ?? ""
    ].join("-");
}

function getProductionUrl(item) {
    if (item.mediaType === "EPISODE") {
        return `/movie/tv/${item.tmdbId}/season/${item.seasonNumber}/episode/${item.episodeNumber}`;
    }

    if (item.mediaType === "TV_SERIES" || item.mediaType === "SEASON") {
        return `/movie/tv/${item.tmdbId}`;
    }

    return `/movie/movie/${item.tmdbId}`;
}

function formatDate(date) {
    if (!date) return "Brak daty";

    return new Date(date).toLocaleDateString("pl-PL", {
        day: "numeric",
        month: "long",
        year: "numeric"
    });
}

async function fetchProduction(item) {
    let endpoint;

    if (item.mediaType === "EPISODE") {
        endpoint =
            `${API_URL}/series/${item.tmdbId}/seasons/` +
            `${item.seasonNumber}/episodes/${item.episodeNumber}`;
    } else if (
        item.mediaType === "TV_SERIES" ||
        item.mediaType === "SEASON"
    ) {
        endpoint = `${API_URL}/series/${item.tmdbId}`;
    } else {
        endpoint = `${API_URL}/movies/${item.tmdbId}`;
    }

    try {
        const response = await fetch(endpoint);

        if (!response.ok) {
            throw new Error("Nie udało się pobrać produkcji.");
        }

        const details = await response.json();

        if (item.mediaType === "SEASON") {
            const seasons = details.seasons || details.Seasons || [];

            const season = seasons.find(
                (entry) =>
                    Number(entry.seasonNumber ?? entry.season_number) ===
                    Number(item.seasonNumber)
            );

            return {
                title:
                    season?.name ||
                    season?.title ||
                    `Sezon ${item.seasonNumber}`,
                posterPath:
                    season?.posterPath ||
                    season?.poster_path ||
                    details.posterPath ||
                    details.poster_path,
                date:
                    season?.airDate ||
                    season?.air_date ||
                    null
            };
        }

        if (item.mediaType === "EPISODE") {
            return {
                title:
                    details.name ||
                    details.title ||
                    `Odcinek ${item.episodeNumber}`,
                posterPath:
                    details.stillPath ||
                    details.still_path ||
                    details.posterPath ||
                    details.poster_path,
                date:
                    details.airDate ||
                    details.air_date ||
                    null
            };
        }

        return {
            title:
                details.name ||
                details.title ||
                "Nieznany tytuł",
            posterPath:
                details.posterPath ||
                details.poster_path,
            date:
                details.releaseDate ||
                details.release_date ||
                details.firstAirDate ||
                details.first_air_date ||
                null
        };
    } catch (error) {
        console.error("Błąd pobierania produkcji:", error);

        return {
            title: "Nie udało się pobrać tytułu",
            posterPath: null,
            date: null
        };
    }
}

function Profile() {
    const navigate = useNavigate();

    const [user, setUser] = useState(null);
    const [reviews, setReviews] = useState([]);
    const [ratings, setRatings] = useState([]);
    const [productions, setProductions] = useState({});
    const [activeTab, setActiveTab] = useState("reviews");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        let cancelled = false;

        async function loadProfile() {
            try {
                setLoading(true);
                setError("");

                const userResponse = await fetch(
                    `${API_URL}/auth/me`,
                    { credentials: "include" }
                );

                if (userResponse.status === 401) {
                    navigate("/login", {
                        state: { from: "/profile" }
                    });
                    return;
                }

                if (!userResponse.ok) {
                    throw new Error(
                        "Nie udało się pobrać danych użytkownika."
                    );
                }

                const userData = await userResponse.json();

                if (cancelled) return;

                setUser(userData);

                const [reviewsResponse, ratingsResponse] =
                    await Promise.all([
                        fetch(`${API_URL}/reviews/me`, {
                            credentials: "include"
                        }),
                        fetch(`${API_URL}/ratings/me`, {
                            credentials: "include"
                        })
                    ]);

                if (
                    reviewsResponse.status === 401 ||
                    ratingsResponse.status === 401
                ) {
                    navigate("/login", {
                        state: { from: "/profile" }
                    });
                    return;
                }

                if (!reviewsResponse.ok || !ratingsResponse.ok) {
                    throw new Error(
                        "Nie udało się pobrać aktywności użytkownika."
                    );
                }

                const [reviewsData, ratingsData] = await Promise.all([
                    reviewsResponse.json(),
                    ratingsResponse.json()
                ]);

                const userReviews = Array.isArray(reviewsData)
                    ? reviewsData
                    : [];

                const userRatings = Array.isArray(ratingsData)
                    ? ratingsData
                    : [];

                if (cancelled) return;

                setReviews(userReviews);
                setRatings(userRatings);

                // Pobieramy szczegóły każdej unikalnej produkcji tylko raz.
                const allItems = [...userReviews, ...userRatings];

                const uniqueItems = [
                    ...new Map(
                        allItems.map((item) => [
                            getProductionKey(item),
                            item
                        ])
                    ).values()
                ];

                const productionResults = await Promise.all(
                    uniqueItems.map(async (item) => ({
                        key: getProductionKey(item),
                        data: await fetchProduction(item)
                    }))
                );

                if (cancelled) return;

                setProductions(
                    Object.fromEntries(
                        productionResults.map((result) => [
                            result.key,
                            result.data
                        ])
                    )
                );
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err.message ||
                        "Wystąpił błąd podczas pobierania profilu."
                    );
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadProfile();

        return () => {
            cancelled = true;
        };
    }, [navigate]);

    const sortedReviews = useMemo(
        () =>
            [...reviews].sort(
                (a, b) =>
                    new Date(b.createdAt) - new Date(a.createdAt)
            ),
        [reviews]
    );

    const sortedRatings = useMemo(
        () =>
            [...ratings].sort(
                (a, b) =>
                    new Date(b.createdAt) - new Date(a.createdAt)
            ),
        [ratings]
    );

    if (loading) {
        return (
            <div className="min-h-screen bg-[#181818] text-white">
                <Navbar />
                <div className="text-center py-32 text-gray-400">
                    Ładowanie profilu...
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="min-h-screen bg-[#181818] text-white">
                <Navbar />
                <div className="max-w-7xl mx-auto px-6 py-20 text-center">
                    <p className="text-red-400 mb-5">{error}</p>
                    <button
                        onClick={() => window.location.reload()}
                        className="bg-[#cf6054] hover:bg-[#b94d43] px-5 py-3 rounded-lg transition"
                    >
                        Spróbuj ponownie
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-[#181818] text-white">
            <Navbar />

            <main className="max-w-7xl mx-auto px-6 py-10">
                {/* Nagłówek profilu */}
                <section className="bg-[#242426] border border-[#303034] rounded-xl p-6 mb-8">
                    <div className="flex flex-col sm:flex-row items-center sm:items-start gap-5">
                        <div className="w-20 h-20 rounded-full bg-[#303034] flex items-center justify-center shrink-0">
                            <span className="text-3xl font-bold text-[#cf6054]">
                                {user?.username?.charAt(0).toUpperCase() || "U"}
                            </span>
                        </div>

                        <div className="text-center sm:text-left">
                            <h1 className="text-3xl font-bold mb-2">
                                {user?.username || "Użytkownik"}
                            </h1>
                            <p className="text-gray-400">
                                Mój profil MovieDiary
                            </p>
                        </div>
                    </div>

                    {/* Statystyki */}
                    <div className="grid grid-cols-2 gap-4 mt-8">
                        <div className="bg-[#303034] rounded-lg p-5 text-center">
                            <p className="text-3xl font-bold text-[#cf6054]">
                                {reviews.length}
                            </p>
                            <p className="text-gray-400 mt-1">
                                Recenzje
                            </p>
                        </div>

                        <div className="bg-[#303034] rounded-lg p-5 text-center">
                            <p className="text-3xl font-bold text-[#cf6054]">
                                {ratings.length}
                            </p>
                            <p className="text-gray-400 mt-1">
                                Oceny
                            </p>
                        </div>
                    </div>
                </section>

                {/* Zakładki */}
                <div className="flex gap-3 border-b border-[#303034] mb-7">
                    <button
                        onClick={() => setActiveTab("reviews")}
                        className={`px-5 py-3 font-medium transition border-b-2 ${
                            activeTab === "reviews"
                                ? "border-[#cf6054] text-[#cf6054]"
                                : "border-transparent text-gray-400 hover:text-white"
                        }`}
                    >
                        Recenzje ({reviews.length})
                    </button>

                    <button
                        onClick={() => setActiveTab("ratings")}
                        className={`px-5 py-3 font-medium transition border-b-2 ${
                            activeTab === "ratings"
                                ? "border-[#cf6054] text-[#cf6054]"
                                : "border-transparent text-gray-400 hover:text-white"
                        }`}
                    >
                        Oceny ({ratings.length})
                    </button>
                </div>

                {/* Recenzje */}
                {activeTab === "reviews" && (
                    <section>
                        {sortedReviews.length === 0 ? (
                            <div className="text-center py-20 bg-[#242426] rounded-xl border border-[#303034]">
                                <p className="text-gray-400 text-lg">
                                    Nie napisałeś jeszcze żadnej recenzji.
                                </p>
                            </div>
                        ) : (
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                                {sortedReviews.map((review) => {
                                    const key = getProductionKey(review);
                                    const production = productions[key];

                                    const poster = production?.posterPath
                                        ? `${IMAGE_URL}w500${production.posterPath}`
                                        : "https://placehold.co/500x750?text=Brak+zdjecia";

                                    return (
                                        <article
                                            key={review.id}
                                            className="bg-[#242426] border border-[#303034] rounded-xl overflow-hidden flex flex-col sm:flex-row"
                                        >
                                            <Link
                                                to={getProductionUrl(review)}
                                                className="sm:w-36 shrink-0"
                                            >
                                                <img
                                                    src={poster}
                                                    alt={production?.title || "Plakat"}
                                                    className="w-full h-56 sm:h-full object-cover"
                                                />
                                            </Link>

                                            <div className="p-5 flex-1 min-w-0">
                                                <div className="flex flex-wrap items-center gap-2 mb-3">
                                                    <span className="text-xs bg-[#303034] text-gray-300 px-2 py-1 rounded">
                                                        {getMediaLabel(review.mediaType)}
                                                    </span>

                                                    <span
                                                        className={`text-xs px-2 py-1 rounded ${
                                                            review.visibility === "PRIVATE"
                                                                ? "bg-yellow-900/40 text-yellow-400"
                                                                : "bg-green-900/40 text-green-400"
                                                        }`}
                                                    >
                                                        {review.visibility === "PRIVATE"
                                                            ? "Prywatna"
                                                            : "Publiczna"}
                                                    </span>
                                                </div>

                                                <Link
                                                    to={getProductionUrl(review)}
                                                    className="text-lg font-bold hover:text-[#e8796e] transition"
                                                >
                                                    {production?.title || "Ładowanie tytułu..."}
                                                </Link>

                                                {review.mediaType === "SEASON" && (
                                                    <p className="text-gray-400 text-sm mt-1">
                                                        Sezon {review.seasonNumber}
                                                    </p>
                                                )}

                                                {review.mediaType === "EPISODE" && (
                                                    <p className="text-gray-400 text-sm mt-1">
                                                        Sezon {review.seasonNumber}, odcinek {review.episodeNumber}
                                                    </p>
                                                )}

                                                <p className="text-gray-500 text-xs mt-2 mb-3">
                                                    {formatDate(review.createdAt)}
                                                </p>

                                                <h3 className="font-semibold text-white mb-2">
                                                    {review.title}
                                                </h3>

                                                <p className="text-gray-300 text-sm leading-relaxed whitespace-pre-wrap line-clamp-4">
                                                    {review.content}
                                                </p>

                                                <Link
                                                    to={getProductionUrl(review)}
                                                    className="inline-block text-[#cf6054] hover:text-[#e8796e] text-sm mt-4 transition"
                                                >
                                                    Zobacz produkcję →
                                                </Link>
                                            </div>
                                        </article>
                                    );
                                })}
                            </div>
                        )}
                    </section>
                )}

                {/* Oceny */}
                {activeTab === "ratings" && (
                    <section>
                        {sortedRatings.length === 0 ? (
                            <div className="text-center py-20 bg-[#242426] rounded-xl border border-[#303034]">
                                <p className="text-gray-400 text-lg">
                                    Nie oceniłeś jeszcze żadnej produkcji.
                                </p>
                            </div>
                        ) : (
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                                {sortedRatings.map((rating) => {
                                    const key = getProductionKey(rating);
                                    const production = productions[key];

                                    const poster = production?.posterPath
                                        ? `${IMAGE_URL}w500${production.posterPath}`
                                        : "https://placehold.co/500x750?text=Brak+zdjecia";

                                    return (
                                        <article
                                            key={rating.id}
                                            className="bg-[#242426] border border-[#303034] rounded-xl overflow-hidden flex flex-col sm:flex-row"
                                        >
                                            <Link
                                                to={getProductionUrl(rating)}
                                                className="sm:w-36 shrink-0"
                                            >
                                                <img
                                                    src={poster}
                                                    alt={production?.title || "Plakat"}
                                                    className="w-full h-56 sm:h-full object-cover"
                                                />
                                            </Link>

                                            <div className="p-5 flex-1 min-w-0">
                                                <span className="text-xs bg-[#303034] text-gray-300 px-2 py-1 rounded">
                                                    {getMediaLabel(rating.mediaType)}
                                                </span>

                                                <Link
                                                    to={getProductionUrl(rating)}
                                                    className="block text-lg font-bold mt-3 hover:text-[#e8796e] transition"
                                                >
                                                    {production?.title || "Ładowanie tytułu..."}
                                                </Link>

                                                {rating.mediaType === "SEASON" && (
                                                    <p className="text-gray-400 text-sm mt-1">
                                                        Sezon {rating.seasonNumber}
                                                    </p>
                                                )}

                                                {rating.mediaType === "EPISODE" && (
                                                    <p className="text-gray-400 text-sm mt-1">
                                                        Sezon {rating.seasonNumber}, odcinek {rating.episodeNumber}
                                                    </p>
                                                )}

                                                <div className="flex items-center gap-2 mt-4">
                                                    <span className="text-gray-400 text-sm">
                                                        Ocena ogólna:
                                                    </span>
                                                    <span className="text-2xl font-bold text-[#cf6054]">
                                                        {Number(rating.value).toFixed(1)}/10
                                                    </span>
                                                </div>

                                                {rating.suggestedAverage != null && (
                                                    <p className="text-gray-400 text-sm mt-1">
                                                        Sugerowana średnia kryteriów:{" "}
                                                        <span className="text-white">
                                                            {Number(rating.suggestedAverage).toFixed(2)}/10
                                                        </span>
                                                    </p>
                                                )}

                                                {rating.scores?.length > 0 && (
                                                    <div className="mt-4 pt-3 border-t border-[#303034]">
                                                        <p className="text-sm font-semibold mb-2">
                                                            Kryteria oceny
                                                        </p>

                                                        <div className="space-y-2">
                                                            {rating.scores.map((score) => (
                                                                <div
                                                                    key={score.id}
                                                                    className="flex justify-between gap-3 text-sm"
                                                                >
                                                                    <span className="text-gray-400">
                                                                        {score.scoreType === "CUSTOM_SCORE"
                                                                            ? score.customName
                                                                            : SCORE_LABELS[score.scoreType] || score.scoreType}
                                                                    </span>

                                                                    <span className="text-white font-medium">
                                                                        {Number(score.score).toFixed(1)}/10
                                                                    </span>
                                                                </div>
                                                            ))}
                                                        </div>
                                                    </div>
                                                )}

                                                <p className="text-gray-500 text-xs mt-4">
                                                    {formatDate(rating.createdAt)}
                                                </p>

                                                <Link
                                                    to={getProductionUrl(rating)}
                                                    className="inline-block text-[#cf6054] hover:text-[#e8796e] text-sm mt-3 transition"
                                                >
                                                    Zobacz produkcję →
                                                </Link>
                                            </div>
                                        </article>
                                    );
                                })}
                            </div>
                        )}
                    </section>
                )}
            </main>
        </div>
    );
}

export default Profile;
