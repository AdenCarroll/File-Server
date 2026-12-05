import React, { createContext, useState, useEffect } from 'react';
import { signIn as signInApi, signUp as signUpApi } from "../api/calls";
import { getCurrentUser } from '../api/calls';
import { useLocation, useNavigate } from "react-router-dom";

export const AuthContext = createContext(undefined);

export const AuthProvider = ({ children }) => {
    const location = useLocation();
    const navigate = useNavigate();
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const [authLoading, setAuthLoading] = useState(true);
    const [currentUser, setCurrentUser] = useState(null);

    console.log("AuthProvider render");

    // to check authentication on any nav changes
    useEffect(() => {
    async function checkAuth() {
        console.log("checkAuth called for path:", location.pathname);
      try {
        const res = await fetch("/api/v1/auth/checkAuth", {
          headers: { Accept: "application/json" },
          credentials: "include",
        });

        const isAuth = await res.json();
        setIsAuthenticated(isAuth);

        if (isAuth) {
          const user = await getCurrentUser();
          setCurrentUser(user);
        } else {
          setCurrentUser(null);
          if (!["/signIn", "/signUp", "/", "/shopdashboard"].includes(location.pathname)) {
            navigate("/signIn");
          }
        }
      } catch {
        setIsAuthenticated(false);
        setCurrentUser(null);
      }

      setAuthLoading(false);
    }

    checkAuth();
    }, [location.pathname, navigate]); 

    async function signIn(data) {
        const user = await signInApi(data);
        setIsAuthenticated(true);
        setCurrentUser(user);
        return user;
    }

    async function signUp(data) {
        await signUpApi(data);
    }

    async function signOut() {
        await fetch("/api/v1/auth/logout", {
            method: "POST",
            credentials: "include"
        });

        setIsAuthenticated(false);
        setCurrentUser(null);
    }

    async function googleLogin(credentialToken) {
  try {
    const res = await fetch(
      `/api/v1/auth/googleLogin?token=${encodeURIComponent(credentialToken)}`,
      {
        method: "POST",
        credentials: "include",
      }
    );

    if (res.ok) {
      const user = await res.json();
      setCurrentUser(user);
      navigate("/files"); 
    } 
    else {
      alert("Google login failed.");
    }
  } catch (err) {
    console.error("googleLogin error:", err);
    alert("Google login failed.");
  }
}

    return (
        <AuthContext.Provider 
            value={{
                isAuthenticated,
                signIn,
                signOut,
                signUp,
                googleLogin,
                authLoading,
                currentUser,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
};
