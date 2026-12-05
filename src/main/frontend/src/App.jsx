import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import SignUp from "./pages/SignUp";
import SignIn from "./pages/SignIn";
import AccountHome from "./pages/Account";
import Files from "./pages/Files";
import Upload from "./pages/Upload";
import "./App.css";

function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/signUp" element={<SignUp />} />
        <Route path="/signIn" element={<SignIn />} />
        <Route path="/account" element={<AccountHome />} />
        <Route path="/files" element={<Files />} />
        <Route path="/upload" element={<Upload />} />
      </Routes> 
    </>
  );
}

export default App;
