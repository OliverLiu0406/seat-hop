import streamlit as st
import requests
import state as s
import model as m

def show():
    left, center, right = st.columns([2,6,2])
    with center:
        with st.form("sign_up_form"):
            st.subheader("Sign up")
            email = st.text_input("Email")
            raw_password_1 = st.text_input("Password", type="password", max_chars=72, placeholder="Between 8 and 16 characters")
            raw_password_2 = st.text_input("Confirm Password", type="password", max_chars=72, placeholder="Re-enter the password")
            st.divider()
            submitted = st.form_submit_button("Sign up", width="stretch", type="primary")
        st.button("Have an account? Click to sign in", type="tertiary", on_click=s.go_to, args=(m.Page.SIGN_IN,))
        if submitted:
            if not email:
                st.error("Email cannot be empty")
            elif len(raw_password_1) < 8 or len(raw_password_1) > 16:
                st.error("Password must between 8 and 16")
            elif raw_password_1 != raw_password_2:
                st.error("Password Not Match")
            else:
                BASE_URL = st.secrets.get("BASE_URL", "http://localhost:8080")
                resp = requests.post(
                    f"{BASE_URL}/api/users/sign_up",
                    json={"email":email, "password":raw_password_1}
                )
                if resp.ok:
                    st.success("Register success!")
                else:
                    st.error(resp.json()["message"])