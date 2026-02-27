<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>License Manager</title>
</head>
<body>
    <h2>Upload License</h2>

    <form method="POST" enctype="multipart/form-data">
    	<input type="text" name="cbHost" placeholder="Enter CodeBeamer Url" required />
    	<br>
        <input type="file" name="licenseFile" accept=".dat" required />
        <br><br>
        <input type="submit" value="Upload">
    </form>

    <p style="color: ${color};">
        ${message}
    </p>
</body>
</html>
