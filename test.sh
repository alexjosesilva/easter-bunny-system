#!/bin/bash; echo "🧪 Executando testes..."; mvn test; (cd frontend && npm test -- --watch=false); echo "✅ Testes concluídos!"
