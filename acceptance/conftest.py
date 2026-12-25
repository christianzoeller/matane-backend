import httpx
import pytest


def pytest_addoption(parser):
    parser.addoption("--base-url", required=True, help="Base URL of the seeded acceptance server")


@pytest.fixture(scope="session")
def client(pytestconfig):
    with httpx.Client(base_url=pytestconfig.getoption("--base-url")) as client:
        yield client
