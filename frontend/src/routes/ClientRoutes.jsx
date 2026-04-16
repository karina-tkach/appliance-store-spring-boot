import ProtectedRoute from "./ProtectedRoute.jsx";
import {Route} from "react-router-dom";
import CartPage from "../pages/CartPage.jsx";
import MyOrdersPage from "../pages/MyOrdersPage.jsx";

const ClientRoutes = [
    <Route path="/cart" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE", "CLIENT"]}>
        <CartPage/>
    </ProtectedRoute>}/>,
    <Route path="/my-orders" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE", "CLIENT"]}>
        <MyOrdersPage/>
    </ProtectedRoute>}/>,
];

export default ClientRoutes;