import streamlit as st

with st.sidebar:
    st.write(f"Hello {st.session_state.username}")
    if st.button("Sign Out", type="primary"):
        st.session_state.token = None
        st.rerun()