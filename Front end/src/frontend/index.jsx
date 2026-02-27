import React from "react";
import ForgeReconciler, { useProductContext } from "@forge/react";
import App from "../app/App";

// const App = () => {
//   const context = useProductContext();
//   console.log(context);
// }

ForgeReconciler.render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);