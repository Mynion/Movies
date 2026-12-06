import { BrowserRouter, Routes, Route } from "react-router";

import Home from "./pages/Home";
import Login from "./pages/Login";
import Register from "./pages/Register";
import MovieDetails from "./pages/MovieDetails";
import Lists from "./pages/Lists";
import History from "./pages/History";
import Profile from "./pages/Profile";

import AdminRoute from "./components/admin/AdminRoute";
import AdminLayout from "./components/admin/AdminLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";
import AdminReports from "./pages/admin/AdminReports";
import AdminReviews from "./pages/admin/AdminReviews";
import AdminUsers from "./pages/admin/AdminUsers";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />

                <Route path="/lists" element={<Lists />} />
                <Route path="/history" element={<History />} />
                <Route path="/profile" element={<Profile />} />

                <Route
                    path="/admin"
                    element={
                        <AdminRoute>
                            <AdminLayout />
                        </AdminRoute>
                    }
                >
                    <Route index element={<AdminDashboard />} />
                    <Route path="reports" element={<AdminReports />} />
                    <Route path="reviews" element={<AdminReviews />} />
                    <Route path="users" element={<AdminUsers />} />
                </Route>

                <Route path="/movie/:type/:id" element={<MovieDetails />} />

                <Route
                    path="/movie/tv/:id/season/:seasonNumber/episode/:episodeNumber"
                    element={<MovieDetails />}
                />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
