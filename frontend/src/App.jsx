import PublicRoutes from "./routes/PublicRoutes.jsx";
import AdminEmployeeRoutes from "./routes/AdminEmployeeRoutes.jsx";
import NotFound from "./pages/NotFoundPage.jsx";
import {Routes, Route} from "react-router-dom";
import Footer from "./components/Footer.jsx";
import Header from "./components/Header.jsx";
import ClientRoutes from "./routes/ClientRoutes.jsx";

function App() {

    return (
        <div className="min-h-screen flex flex-col">
            <Header/>
            <main className="flex-1">
                <Routes>
                    {PublicRoutes}
                    {AdminEmployeeRoutes}
                    {ClientRoutes}
                    <Route path="*" element={<NotFound />} />
                </Routes>
            </main>
            <Footer/>
        </div>
    );
}

export default App