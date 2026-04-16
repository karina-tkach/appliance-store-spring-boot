import ErrorPage from "../pages/ErrorPage.jsx";
import HomePage from "../pages/HomePage.jsx";
import LoginPage from "../pages/LoginPage.jsx";
import RegisterPage from "../pages/RegisterPage.jsx";
import {Route} from "react-router-dom";
import ManufacturersPage from "../pages/ManufacturersPage.jsx";
import AppliancesPage from "../pages/AppliancesPage.jsx";
import ApplianceDetailsPage from "../pages/ApplianceDetailsPage.jsx";
import CancelPage from "../pages/CancelPage.jsx";
import SuccessPage from "../pages/SuccessPage.jsx";

const PublicRoutes = [
    <Route path="/" element={<HomePage />} />,
    <Route path="/login" element={<LoginPage />} />,
    <Route path="/register" element={<RegisterPage />} />,
    <Route path="/manufacturers" element={<ManufacturersPage />} />,
    <Route path="/appliances" element={<AppliancesPage />} />,
    <Route path="/appliances/:id" element={<ApplianceDetailsPage/>} />,

    <Route path="/cancel" element={<CancelPage />} />,
    <Route path="/success" element={<SuccessPage />} />,

    <Route path="/error" element={<ErrorPage />} />
];

export default PublicRoutes;