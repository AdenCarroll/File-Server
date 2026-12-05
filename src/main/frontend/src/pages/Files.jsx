import { useEffect, useState, useContext } from "react";
import {
  Card, CardBody, CardTitle,
  Table, Button, Spinner, Alert
} from "reactstrap";
import { AuthContext } from "../contexts/AuthProvider.jsx";

export default function Files() {
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const { currentUser } = useContext(AuthContext);

  console.log("currentUser:", currentUser);

  async function loadFiles() {
    if (!currentUser) return; 
    setLoading(true);
    setError("");

    try {
      const email = currentUser?.userInfo?.email;
      const res = await fetch("http://localhost:8080/api/files", {
        headers: { "X-User-Email": email }
      });
      if (!res.ok) throw new Error(`Failed to load files (${res.status})`);
      const data = await res.json();
      setFiles(data);
    } catch (e) {
      setError(e.message || "Failed to load files");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadFiles();
  }, [currentUser]); 

  return (
    <div className="myContainer" >
    <Card>
      <CardBody>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <CardTitle tag="h4" className="mb-0">Your Files</CardTitle>
        </div>

        {error && <Alert color="danger">{error}</Alert>}

        {loading ? (
          <div className="text-muted"><Spinner size="sm" className="me-2" />Loading…</div>
        ) : files.length === 0 ? (
          <div className="text-muted">No files uploaded yet.</div>
        ) : (
          <Table responsive hover>
            <thead>
              <tr>
                <th>Name</th>
                <th>Size</th>
                <th>Uploaded</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {files.map((f) => (
                <tr key={f.storedName}>
                  <td>{f.originalNameGuess}</td>
                  <td>{Math.round((f.size || 0) / 1024)} KB</td>
                  <td>{f.lastModified ? new Date(f.lastModified).toLocaleString() : "-"}</td>
                  <td className="text-end">
                    <Button
                      size="sm"
                      className="button"
                      onClick={() => {
                        const email = currentUser?.userInfo?.email;
                        fetch(`http://localhost:8080/api/files/${encodeURIComponent(f.storedName)}/download`, {
                          headers: { "X-User-Email": email }
                        })
                        .then(res => res.blob())
                        .then(blob => {
                          const url = window.URL.createObjectURL(blob);
                          const a = document.createElement("a");
                          a.href = url;
                          a.download = f.originalNameGuess || f.storedName;
                          a.click();
                          window.URL.revokeObjectURL(url);
                        });
                      }}
                    >
                      Download
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </CardBody>
    </Card>
    </div>
  );
}