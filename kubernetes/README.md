# Déploiement Kubernetes de UniFlow (Minikube)

## Contenu du dossier

| Fichier | Rôle |
|---|---|
| `namespace.yaml` | Espace de noms `uniflow` |
| `configmap.yaml` | Configuration non sensible (URL de la base) |
| `secret.yaml` | **Modèle** du secret (à ne pas appliquer tel quel) |
| `postgres-service.yaml` | Service headless `db` pour PostgreSQL |
| `postgres-statefulset.yaml` | PostgreSQL 16 avec volume persistant (PVC 1 Gi) |
| `deployment.yaml` | Application (2 réplicas, RollingUpdate, probes) |
| `service.yaml` | Service `web` (port 8080) |

## Déploiement

```bash
minikube start
kubectl apply -f kubernetes/namespace.yaml

# Le vrai secret est généré, jamais versionné
kubectl -n uniflow create secret generic db-credentials \
  --from-literal=POSTGRES_DB=uniflow \
  --from-literal=POSTGRES_USER=uniflow \
  --from-literal=POSTGRES_PASSWORD="$(openssl rand -hex 16)"

kubectl apply -f kubernetes/configmap.yaml \
  -f kubernetes/postgres-service.yaml \
  -f kubernetes/postgres-statefulset.yaml \
  -f kubernetes/service.yaml \
  -f kubernetes/deployment.yaml

kubectl -n uniflow rollout status statefulset/db
kubectl -n uniflow rollout status deployment/web
```

Pour utiliser une image construite localement :

```bash
minikube image load uniflow-web:latest
kubectl -n uniflow set image deployment/web web=uniflow-web:latest
```

## Accès à l'application

```bash
kubectl -n uniflow port-forward svc/web 8080:8080
```

- Swagger UI : http://localhost:8080/swagger-ui.html
- Santé : http://localhost:8080/actuator/health/readiness

## Observation

```bash
kubectl -n uniflow get pods,svc,pvc
kubectl -n uniflow logs deployment/web --tail=50
kubectl -n uniflow describe pod -l app=web
```

## Diagnostic d'un Pod en échec

```bash
kubectl -n uniflow set image deployment/web web=uniflow-web:inexistante
kubectl -n uniflow get pods                 # ErrImagePull / ImagePullBackOff
kubectl -n uniflow describe pod -l app=web  # Events : Failed to pull image
kubectl -n uniflow rollout undo deployment/web
```

Grâce à `maxUnavailable: 0`, les anciens pods restent disponibles pendant la panne.

## Mise à l'échelle

```bash
kubectl -n uniflow scale deployment/web --replicas=3
kubectl -n uniflow scale deployment/web --replicas=2
```

## Mise à jour progressive (rolling update)

```bash
kubectl -n uniflow set image deployment/web web=uniflow-web:1.1.0
kubectl -n uniflow rollout status deployment/web
kubectl -n uniflow rollout history deployment/web
```

## Nettoyage

```bash
kubectl delete namespace uniflow
minikube stop
```