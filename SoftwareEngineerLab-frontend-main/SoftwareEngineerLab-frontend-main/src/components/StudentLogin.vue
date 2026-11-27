<template>
  <!-- Full-screen background wrapper -->
  <div class="login-container">
    <!-- Centered login form card -->
    <div class="edit-form">
      <h4>Login</h4>
      <form @submit.prevent="login">

  <!-- User ID -->
  <div>
    <label for="userId">User ID: </label>
    <input
      type="text"
      id="userId"
      v-model="studentLoginRequest.userId"
      required
    />
  </div>

  <!-- Password -->
  <div>
    <label for="password">Password: </label>
    <input
      type="password"
      id="password"
      v-model="studentLoginRequest.password"
      required
    />
  </div>

  <!-- Role Selection -->
  <div class="role-group">
    <label>
      <input
        type="radio"
        name="role"
        value="STUDENT"
        v-model="studentLoginRequest.role"
      />
      Student
    </label>

    <label>
      <input
        type="radio"
        name="role"
        value="FACULTY"
        v-model="studentLoginRequest.role"
      />
      Faculty
    </label>
  </div>

  <!-- Buttons -->
  <div class="button-group">
    <button type="submit">Login</button>
    <button
      type="button"
      @click="openCreateModal"
      class="create-btn"
    >
      Create
    </button>
  </div>

</form>
      <p v-if="message" style="color: red;">{{ message }}</p>
    </div>

    <!-- Create Student Info Modal Pop-up -->
    <div v-if="showModal" class="modal-overlay">
      <div class="modal-card">
        <h4>Create Student Account</h4>
        <form @submit.prevent="submitRegistration">
          <div>
            <label for="newStudentId">Student ID: </label>
            <input type="text" id="newStudentId" v-model="newStudent.studentId" required />
          </div>
          <div>
            <label for="newPassword">Password: </label>
            <input type="password" id="newPassword" v-model="newStudent.password" required />
          </div>
          <div>
            <label for="studentName">Full Name: </label>
            <input type="text" id="studentName" v-model="newStudent.name" required />
          </div>
          <div>
            <label for="studentEmail">Email: </label>
            <input type="email" id="studentEmail" v-model="newStudent.email" required />
          </div>

          <div class="button-group">
            <button type="submit" class="submit-btn">Submit</button>
            <button type="button" @click="closeCreateModal" class="cancel-btn">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import LoginService from "../services/LoginService";

export default {
  name: "studentLogin",

  data() {
    return {
      studentLoginRequest: {
  userId: "",
  password: "",
  role: "STUDENT"
},
      message: "",
      showModal: false,
      newStudent: {
        studentId: "",
        password: "",
        name: "",
        email: ""
      }
    };
  },

  methods: {
    login() {
  this.message = "";

  LoginService.login(this.studentLoginRequest)
    .then(response => {

      console.log("Raw response:", response);

      const resData = response.data || {};

      // Check backend response
      if (resData.status !== "success" ||
          !resData.userId ||
          !["STUDENT", "FACULTY"].includes(resData.role)) {
        this.message = "Invalid backend response.";
        return;
      }

      const currentRole = resData.role;
      const currentUserId = resData.userId;

      // Save login information
      localStorage.setItem("userId", currentUserId);
      localStorage.setItem("userRole", currentRole);

      // Keep compatibility with previous Student Dashboard
      localStorage.setItem("sid", currentUserId);

      alert("Login success! Role: " + currentRole);

      // Redirect based on role
      if (currentRole === "FACULTY") {
        this.$router.push("/faculty");
      } else {
        this.$router.push("/helloworld");
      }

    })
    .catch(e => {
      this.studentLoginRequest.userId = "";
      this.studentLoginRequest.password = "";

      this.message = e.response?.data?.message ||
        "Login failed, check internet or credential";

      console.error(e);
    });
},

    openCreateModal() {
      this.showModal = true;
    },

    closeCreateModal() {
      this.showModal = false;
      this.newStudent = { studentId: "", password: "", name: "", email: "" };
    },

    submitRegistration() {
      LoginService.register(this.newStudent)
        .then(response => {
          alert(response.data.message);
          this.closeCreateModal();
        })
        .catch(e => {
          alert(e.response?.data?.message || "Registration failed, please try again.");
          console.error(e);
        });
    }
  },

  mounted() {
    this.message = "";
  }
};
</script>

<style scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  background-color: #cfd8dc;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.edit-form {
  max-width: 320px;
  width: 100%;
  padding: 25px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
}

.edit-form div, .modal-card div {
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
}

.edit-form label, .modal-card label {
  font-size: 0.9rem;
  margin-bottom: 4px;
  font-weight: bold;
}

.edit-form input, .modal-card input {
  padding: 6px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.button-group button {
  flex: 1;
  padding: 8px;
  cursor: pointer;
  border-radius: 4px;
}

.create-btn {
  background-color: #e0e0e0;
  border: 1px solid #ccc;
}

.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}

.modal-card {
  max-width: 360px;
  width: 100%;
  padding: 25px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.3);
}

.submit-btn {
  background-color: #4CAF50;
  color: white;
  border: none;
}

.cancel-btn {
  background-color: #f44336;
  color: white;
  border: none;
}
.edit-form .role-group {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 20px;
  margin: 10px 0;
}

.role-group label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}
</style>