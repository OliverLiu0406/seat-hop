import streamlit as st

#init a new session_state_token
#This variable is used to store user's Token
if "token" not in st.session_state:
    st.session_state.token = None

if "username" not in st.session_state:
    st.session_state.username = None

if "role" not in st.session_state:
    st.session_state.role = None

#page List
sign_in = st.Page("views/sign_in.py", title="Sign in", url_path="sign_in")
sign_up = st.Page("views/sign_up.py", title="Sign up", url_path="sign_up")
dashboard = st.Page("views/dashboard.py", title="dashboard", url_path="dashboard")

#Redirect to appropriate page
if st.session_state.token is None:
    pg = st.navigation([sign_in, sign_up], position="hidden")
else:
    pg = st.navigation([dashboard])

pg.run()