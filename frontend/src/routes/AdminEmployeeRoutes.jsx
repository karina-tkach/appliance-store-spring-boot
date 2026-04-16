import ProtectedRoute from "./ProtectedRoute.jsx";
import {Route} from "react-router-dom";
import AppliancesTable from "../pages/AppliancesTable.jsx";
import ApplianceForm from "../pages/ApplianceForm.jsx";
import ManufacturersTable from "../pages/ManufacturersTable.jsx";
import ManufacturerForm from "../pages/ManufacturerForm.jsx";
import UsersTable from "../pages/UsersTable.jsx";
import UserForm from "../pages/UserForm.jsx";
import OrdersTable from "../pages/OrdersTable.jsx";
import OrderForm from "../pages/OrderForm.jsx";

const AdminEmployeeRoutes = [
    <Route path="/admin/appliances" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <AppliancesTable/>
    </ProtectedRoute>}/>,
    <Route path="/admin/appliances/add" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <ApplianceForm/>
    </ProtectedRoute>}/>,
    <Route path="/admin/appliances/edit/:id" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <ApplianceForm/>
    </ProtectedRoute>}/>,

    <Route path="/admin/manufacturers" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <ManufacturersTable/>
    </ProtectedRoute>}/>,
    <Route path="/admin/manufacturers/add" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <ManufacturerForm/>
    </ProtectedRoute>}/>,
    <Route path="/admin/manufacturers/edit/:id" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <ManufacturerForm/>
    </ProtectedRoute>}/>,

    <Route path="/users" element={<ProtectedRoute roles={["ADMIN"]}>
        <UsersTable/>
    </ProtectedRoute>}/>,
    <Route path="/users/add" element={<ProtectedRoute roles={["ADMIN"]}>
        <UserForm/>
    </ProtectedRoute>}/>,
    <Route path="/users/edit/:id" element={<ProtectedRoute roles={["ADMIN"]}>
        <UserForm/>
    </ProtectedRoute>}/>,

    <Route path="/admin/orders" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <OrdersTable/>
    </ProtectedRoute>}/>,
    <Route path="/admin/orders/edit/:id" element={<ProtectedRoute roles={["ADMIN", "EMPLOYEE"]}>
        <OrderForm/>
    </ProtectedRoute>}/>,

];

export default AdminEmployeeRoutes;